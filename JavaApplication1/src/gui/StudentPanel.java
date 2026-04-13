/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentPanel extends JPanel {

    JTable table;
    DefaultTableModel model;

    public StudentPanel() {
        setLayout(new BorderLayout());

        String[] columns = {"Student ID", "Name", "Email", "Branch", "CGPA"};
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

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        updateBtn.addActionListener(e -> updateStudent());
    }

    private void addStudent() {
        String id = JOptionPane.showInputDialog("Enter Student ID:");
        String name = JOptionPane.showInputDialog("Enter Name:");
        String email = JOptionPane.showInputDialog("Enter Email:");
        String branch = JOptionPane.showInputDialog("Enter Branch:");
        String cgpa = JOptionPane.showInputDialog("Enter CGPA:");

        model.addRow(new Object[]{id, name, email, branch, cgpa});
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();

        if (row != -1) {
            model.removeRow(row);
        } else {
            JOptionPane.showMessageDialog(this, "Select a row");
        }
    }

    private void updateStudent() {
        int row = table.getSelectedRow();

        if (row != -1) {
            String id = JOptionPane.showInputDialog("Student ID:", model.getValueAt(row, 0));
            String name = JOptionPane.showInputDialog("Name:", model.getValueAt(row, 1));
            String email = JOptionPane.showInputDialog("Email:", model.getValueAt(row, 2));
            String branch = JOptionPane.showInputDialog("Branch:", model.getValueAt(row, 3));
            String cgpa = JOptionPane.showInputDialog("CGPA:", model.getValueAt(row, 4));

            model.setValueAt(id, row, 0);
            model.setValueAt(name, row, 1);
            model.setValueAt(email, row, 2);
            model.setValueAt(branch, row, 3);
            model.setValueAt(cgpa, row, 4);
        } else {
            JOptionPane.showMessageDialog(this, "Select a row");
        }
    }
}