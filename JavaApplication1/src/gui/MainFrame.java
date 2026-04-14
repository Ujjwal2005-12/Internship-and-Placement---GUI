package gui;

import com.google.gson.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;

    public MainFrame() {
        setTitle("Student Dashboard");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Profile", createProfilePanel());
        tabbedPane.addTab("Drives", createDrivesPanel());
        tabbedPane.addTab("Announcements", createAnnouncementsPanel());
        tabbedPane.addTab("Offers", createOffersPanel());

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField batchField = new JTextField();
        JTextField emailField = new JTextField();
        emailField.setEditable(false);
        JTextField branchField = new JTextField();
        JTextField cgpaField = new JTextField();
        JButton updateBtn = new JButton("Update Profile");

        panel.add(new JLabel("Batch:")); panel.add(batchField);
        panel.add(new JLabel("Email (Read Only):")); panel.add(emailField);
        panel.add(new JLabel("Branch:")); panel.add(branchField);
        panel.add(new JLabel("CGPA:")); panel.add(cgpaField);
        panel.add(new JLabel("")); panel.add(updateBtn);

        // Load profile
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() throws Exception {
                try {
                    Map<String, Object> res = ApiClient.get("/api/v1/students/me");
                    if ((int) res.get("status") == 200) {
                        JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                        if (obj.has("data") && !obj.get("data").isJsonNull()) {
                            JsonObject student = obj.getAsJsonObject("data");
                            SwingUtilities.invokeLater(() -> {
                                batchField.setText(student.has("batch") && !student.get("batch").isJsonNull() ? student.get("batch").getAsString() : "");
                                emailField.setText(student.has("email") && !student.get("email").isJsonNull() ? student.get("email").getAsString() : "");
                                branchField.setText(student.has("branch") && !student.get("branch").isJsonNull() ? student.get("branch").getAsString() : "");
                                cgpaField.setText(student.has("cgpa") && !student.get("cgpa").isJsonNull() ? student.get("cgpa").getAsString() : "");
                            });
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return null;
            }
        }.execute();

        updateBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        String json = "{ \"batch\":\"" + batchField.getText() +
                                "\", \"branch\":\"" + branchField.getText() +
                                "\", \"cgpa\":" + (cgpaField.getText().isEmpty() ? "0" : cgpaField.getText()) + " }";
                        Map<String, Object> res = ApiClient.put("/api/v1/students/me", json);
                        System.out.println("Update Profile Response: " + res);
                        SwingUtilities.invokeLater(() -> {
                            if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                                JOptionPane.showMessageDialog(panel, "Profile updated!");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                            }
                        });
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createDrivesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Company ID", "Title", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton loadBtn = new JButton("Refresh Drives");
        JButton applyBtn = new JButton("Apply");
        JPanel btnPanel = new JPanel(); btnPanel.add(loadBtn); btnPanel.add(applyBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        Map<String, Object> res = ApiClient.get("/api/v1/drives");
                        if ((int) res.get("status") == 200) {
                            JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                            if (obj.has("data") && !obj.get("data").isJsonNull()) {
                                JsonArray drives = obj.getAsJsonArray("data");
                                SwingUtilities.invokeLater(() -> {
                                    model.setRowCount(0);
                                    for (JsonElement el : drives) {
                                        JsonObject d = el.getAsJsonObject();
                                        model.addRow(new Object[]{ 
                                            d.has("id") ? d.get("id").getAsInt() : 0, 
                                            d.has("company_id") ? d.get("company_id").getAsInt() : 0, 
                                            d.has("title") && !d.get("title").isJsonNull() ? d.get("title").getAsString() : "Drive", 
                                            d.has("date_of_visit") && !d.get("date_of_visit").isJsonNull() ? d.get("date_of_visit").getAsString() : "" });
                                    }
                                });
                            }
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        applyBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(panel, "Select a drive!"); return; }
            int driveId = (int) model.getValueAt(row, 0);
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        Map<String, Object> res = ApiClient.post("/api/v1/drives/" + driveId + "/applications", "{}");
                        System.out.println("Apply Drive Response: " + res);
                        SwingUtilities.invokeLater(() -> {
                            if ((int) res.get("status") == 201 || (int) res.get("status") == 200) {
                                JOptionPane.showMessageDialog(panel, "Applied Successfully!");
                            } else {
                                JOptionPane.showMessageDialog(panel, "Failed: " + res.get("body"));
                            }
                        });
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        SwingUtilities.invokeLater(() -> loadBtn.doClick());
        return panel;
    }

    private JPanel createAnnouncementsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Title", "Content"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton loadBtn = new JButton("Refresh");
        panel.add(loadBtn, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        Map<String, Object> res = ApiClient.get("/api/v1/announcements");
                        if ((int) res.get("status") == 200) {
                            JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                            if (obj.has("data") && !obj.get("data").isJsonNull()) {
                                JsonArray arr = obj.getAsJsonArray("data");
                                SwingUtilities.invokeLater(() -> {
                                    model.setRowCount(0);
                                    for (JsonElement el : arr) {
                                        JsonObject a = el.getAsJsonObject();
                                        model.addRow(new Object[]{ 
                                            a.has("id") ? a.get("id").getAsInt() : 0, 
                                            a.has("title") && !a.get("title").isJsonNull() ? a.get("title").getAsString() : "", 
                                            a.has("content") && !a.get("content").isJsonNull() ? a.get("content").getAsString() : "" });
                                    }
                                });
                            }
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        SwingUtilities.invokeLater(() -> loadBtn.doClick());
        return panel;
    }

    private JPanel createOffersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Offer ID", "Role", "CTC", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton loadBtn = new JButton("Refresh");
        JButton acceptBtn = new JButton("Accept");
        JButton rejectBtn = new JButton("Reject");
        JPanel btnPanel = new JPanel(); btnPanel.add(loadBtn); btnPanel.add(acceptBtn); btnPanel.add(rejectBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() {
                    try {
                        Map<String, Object> res = ApiClient.get("/api/v1/offers/students/me");
                        if ((int) res.get("status") == 200) {
                            JsonObject obj = JsonParser.parseString((String) res.get("body")).getAsJsonObject();
                            if (obj.has("data") && !obj.get("data").isJsonNull()) {
                                JsonArray arr = obj.getAsJsonArray("data");
                                SwingUtilities.invokeLater(() -> {
                                    model.setRowCount(0);
                                    for (JsonElement el : arr) {
                                        JsonObject o = el.getAsJsonObject();
                                        model.addRow(new Object[]{ 
                                            o.has("id") ? o.get("id").getAsInt() : 0, 
                                            o.has("role") && !o.get("role").isJsonNull() ? o.get("role").getAsString() : "", 
                                            o.has("ctc") && !o.get("ctc").isJsonNull() ? o.get("ctc").getAsString() : "", 
                                            o.has("status") && !o.get("status").isJsonNull() ? o.get("status").getAsString() : "PENDING" });
                                    }
                                });
                            }
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return null;
                }
            }.execute();
        });

        acceptBtn.addActionListener(e -> updateOfferStatus(panel, table, model, "ACCEPTED", loadBtn));
        rejectBtn.addActionListener(e -> updateOfferStatus(panel, table, model, "REJECTED", loadBtn));

        SwingUtilities.invokeLater(() -> loadBtn.doClick());
        return panel;
    }

    private void updateOfferStatus(JPanel panel, JTable table, DefaultTableModel model, String status, JButton loadBtn) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(panel, "Select an offer!"); return; }
        int offerId = (int) model.getValueAt(row, 0);
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                try {
                    String json = "{ \"status\": \"" + status + "\" }";
                    Map<String, Object> res = ApiClient.put("/api/v1/offers/" + offerId, json);
                    System.out.println("Update Offer Response: " + res);
                    SwingUtilities.invokeLater(() -> {
                        if ((int) res.get("status") == 200 || (int) res.get("status") == 201) {
                            JOptionPane.showMessageDialog(panel, "Offer " + status);
                            loadBtn.doClick();
                        } else {
                            JOptionPane.showMessageDialog(panel, "Error: " + res.get("body"));
                        }
                    });
                } catch (Exception ex) { ex.printStackTrace(); }
                return null;
            }
        }.execute();
    }


}
