package gui;

import com.google.gson.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class CompanyFrame extends JFrame {
    private JTabbedPane tabbedPane;

    public CompanyFrame() {
        setTitle("Company Dashboard");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Profile", createProfilePanel());
        tabbedPane.addTab("Drives", createDrivesPanel());
        tabbedPane.addTab("Applications", createApplicationsPanel());
        tabbedPane.addTab("Rounds", createRoundsPanel());
        tabbedPane.addTab("Round Results", createRoundResultsPanel());

        add(tabbedPane);
        setVisible(true);
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField nameField = new JTextField();
        JTextField domainField = new JTextField();
        JButton updateBtn = new JButton("Update Profile");

        panel.add(new JLabel("Company Name:")); panel.add(nameField);
        panel.add(new JLabel("Domain:")); panel.add(domainField);
        panel.add(new JLabel("")); panel.add(updateBtn);

        // Load profile
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                try {
                    Map<String, Object> res = ApiClient.get("/api/v1/company/me");
                    if ((int) res.get("status") == 200) {
                        JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                        if (obj.has("data") && !obj.get("data").isJsonNull()) {
                            JsonObject company = obj.getAsJsonObject("data");
                            SwingUtilities.invokeLater(() -> {
                                nameField.setText(company.has("name") && !company.get("name").isJsonNull() ? company.get("name").getAsString() : "");
                                domainField.setText(company.has("domain") && !company.get("domain").isJsonNull() ? company.get("domain").getAsString() : "");
                            });
                        }
                    }
                } catch(Exception e) { e.printStackTrace(); }
                return null;
            }
        }.execute();

        updateBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        String json = "{ \"name\": \"" + nameField.getText() + "\", \"domain\": \"" + domainField.getText() + "\" }";
                        Map<String, Object> res = ApiClient.put("/api/v1/company/me", json);
                        System.out.println("Update Company Details: " + res);
                        SwingUtilities.invokeLater(() -> {
                            if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                                JOptionPane.showMessageDialog(panel, "Updated");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                            }
                        });
                    } catch(Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrap.add(panel, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel createDrivesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Drive ID", "Title", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel();
        JTextField titleField = new JTextField(15);
        JTextField dateField = new JTextField(10);
        JButton createBtn = new JButton("Create Drive");
        inputPanel.add(new JLabel("Title:")); inputPanel.add(titleField);
        inputPanel.add(new JLabel("Date (YYYY-MM-DD):")); inputPanel.add(dateField);
        inputPanel.add(createBtn);
        panel.add(inputPanel, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        String dt = dateField.getText().trim();
                        if (dt.isEmpty()) dt = "2024-01-01"; // Fallback placeholder
                        String json = "{ \"title\": \"" + titleField.getText() + "\", \"date_of_visit\": \"" + dt + "\" }";
                        Map<String, Object> res = ApiClient.post("/api/v1/drives", json);
                        SwingUtilities.invokeLater(() -> {
                            System.out.println("Drive creation response: " + res);
                            if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                                JOptionPane.showMessageDialog(panel, "Drive Created");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                            }
                        });
                    } catch(Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        return panel;
    }

    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"App ID", "Student ID", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel topPanel = new JPanel();
        JTextField driveIdField = new JTextField(5);
        JButton loadBtn = new JButton("Load Applicants");
        topPanel.add(new JLabel("Drive ID:")); topPanel.add(driveIdField); topPanel.add(loadBtn);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel();
        JButton shortlistBtn = new JButton("Shortlist");
        JButton rejectBtn = new JButton("Reject");
        btnPanel.add(shortlistBtn); btnPanel.add(rejectBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> {
            String did = driveIdField.getText();
            if (did.isEmpty()) return;
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        Map<String, Object> res = ApiClient.get("/api/v1/drives/" + did + "/applications");
                        if ((int) res.get("status") == 200) {
                            JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                            if (obj.has("data") && !obj.get("data").isJsonNull()) {
                                JsonArray arr = obj.getAsJsonArray("data");
                                SwingUtilities.invokeLater(() -> {
                                    model.setRowCount(0);
                                    for(JsonElement el : arr) {
                                        JsonObject a = el.getAsJsonObject();
                                        model.addRow(new Object[]{ 
                                            a.has("id") ? a.get("id").getAsInt() : 0, 
                                            a.has("student_id") ? a.get("student_id").getAsInt() : 0, 
                                            a.has("status") && !a.get("status").isJsonNull() ? a.get("status").getAsString() : "PENDING" });
                                    }
                                });
                            }
                        }
                    } catch(Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        shortlistBtn.addActionListener(e -> updateAppStatus(panel, table, model, "SHORTLISTED", loadBtn));
        rejectBtn.addActionListener(e -> updateAppStatus(panel, table, model, "REJECTED", loadBtn));

        return panel;
    }

    private void updateAppStatus(JPanel panel, JTable table, DefaultTableModel model, String status, JButton loadBtn) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(panel, "Select an application!"); return; }
        int appId = (int) model.getValueAt(row, 0);
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                try {
                    String json = "{ \"status\": \"" + status + "\" }";
                    Map<String, Object> res = ApiClient.put("/api/v1/applications/" + appId + "/status", json);
                    SwingUtilities.invokeLater(() -> {
                        System.out.println("App status response: " + res);
                        if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                            JOptionPane.showMessageDialog(panel, "Status Updated");
                            loadBtn.doClick();
                        } else {
                            JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                        }
                    });
                } catch(Exception ex) { ex.printStackTrace(); }
                return null;
            }
        }.execute();
    }

    private JPanel createRoundsPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        JTextField driveIdField = new JTextField();
        JTextField roundNameField = new JTextField();
        JTextField seqNoField = new JTextField("1"); // Added seqNo field
        JButton createBtn = new JButton("Create Round");

        panel.add(new JLabel("Drive ID:")); panel.add(driveIdField);
        panel.add(new JLabel("Round Name/Type:")); panel.add(roundNameField);
        panel.add(new JLabel("Sequence No:")); panel.add(seqNoField);
        panel.add(new JLabel("")); panel.add(createBtn);

        createBtn.addActionListener(e -> {
            String did = driveIdField.getText();
            String name = roundNameField.getText();
            String seq = seqNoField.getText();
            if (did.isEmpty() || name.isEmpty() || seq.isEmpty()) return;
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        String json = "{ \"name\": \"" + name + "\", \"seq_no\": " + seq + " }"; 
                        Map<String, Object> res = ApiClient.post("/api/v1/drives/" + did + "/rounds", json);
                        SwingUtilities.invokeLater(() -> {
                            System.out.println("Round create response: " + res);
                            if ((int) res.get("status") == 201 || (int) res.get("status") == 200) {
                                JOptionPane.showMessageDialog(panel, "Round Created");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                            }
                        });
                    } catch(Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrap.add(panel, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel createRoundResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel inputPanel = new JPanel();
        JTextField roundIdField = new JTextField(5);
        JTextField studentIdField = new JTextField(5);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"PASS", "FAIL"});
        JButton markBtn = new JButton("Submit Result");
        
        inputPanel.add(new JLabel("Round ID:")); inputPanel.add(roundIdField);
        inputPanel.add(new JLabel("Student ID:")); inputPanel.add(studentIdField);
        inputPanel.add(new JLabel("Status:")); inputPanel.add(statusBox);
        inputPanel.add(markBtn);

        panel.add(inputPanel, BorderLayout.NORTH);

        markBtn.addActionListener(e -> {
            String rid = roundIdField.getText();
            String sid = studentIdField.getText();
            String status = statusBox.getSelectedItem().toString();
            if (rid.isEmpty() || sid.isEmpty()) return;
            
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        String json = "{ \"student_id\": " + sid + ", \"status\": \"" + status + "\" }";
                        Map<String, Object> res = ApiClient.post("/api/v1/rounds/" + rid + "/results", json);
                        SwingUtilities.invokeLater(() -> {
                            System.out.println("Mark result response: " + res);
                            if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                                JOptionPane.showMessageDialog(panel, "Result Saved");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                            }
                        });
                    } catch(Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        return panel;
    }
}
