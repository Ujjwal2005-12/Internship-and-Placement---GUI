package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.*;
import java.io.*;

public class ApplicationFrame extends JFrame {

    JTable table;
    DefaultTableModel model;

    public ApplicationFrame() {
        setTitle("Applications");
        setSize(700, 400);
        setLocationRelativeTo(null);

        String[] columns = {"App ID", "Student ID", "Drive ID", "Status"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton updateBtn = new JButton("Update");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(updateBtn);
        updateBtn.addActionListener(e -> updateApplication());
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addApplication());
        deleteBtn.addActionListener(e -> deleteApplication());

        setVisible(true);
    }

    private void addApplication() {
        String appId = JOptionPane.showInputDialog("Enter Application ID:");
        String studentId = JOptionPane.showInputDialog("Enter Student ID:");
        String driveId = JOptionPane.showInputDialog("Enter Drive ID:");
        String status = JOptionPane.showInputDialog("Enter Status:");

        model.addRow(new Object[]{appId, studentId, driveId, status});
    }

    private void deleteApplication() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow != -1) {
            model.removeRow(selectedRow);
        } else {
            JOptionPane.showMessageDialog(this, "Select a row to delete");
        }
    }
    private void loadApplicationsFromAPI() {
    try {
        URL url = new URL("http://localhost:5000/api/v1/applications");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        String line;
        StringBuilder response = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();

        System.out.println(response.toString());

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void updateApplication() {
    int selectedRow = table.getSelectedRow();

    if (selectedRow != -1) {
        String appId = JOptionPane.showInputDialog("Enter Application ID:", model.getValueAt(selectedRow, 0));
        String studentId = JOptionPane.showInputDialog("Enter Student ID:", model.getValueAt(selectedRow, 1));
        String driveId = JOptionPane.showInputDialog("Enter Drive ID:", model.getValueAt(selectedRow, 2));
        String status = JOptionPane.showInputDialog("Enter Status:", model.getValueAt(selectedRow, 3));

        model.setValueAt(appId, selectedRow, 0);
        model.setValueAt(studentId, selectedRow, 1);
        model.setValueAt(driveId, selectedRow, 2);
        model.setValueAt(status, selectedRow, 3);

    } else {
        JOptionPane.showMessageDialog(this, "Select a row to update");
    }
}
}