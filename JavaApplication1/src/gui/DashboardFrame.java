/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    JPanel contentPanel;

    public DashboardFrame() {
        setTitle("Dashboard");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

       JPanel sidebar = new JPanel();
sidebar.setBackground(new Color(30, 30, 60));
        sidebar.setLayout(new GridLayout(5, 1, 10, 10));
        sidebar.setPreferredSize(new Dimension(150, 0));

        JButton studentBtn = new JButton("Students");
        JButton driveBtn = new JButton("Drives");
        JButton appBtn = new JButton("Applications");
        JButton companyBtn = new JButton("Companies");
studentBtn.setForeground(Color.WHITE);
studentBtn.setBackground(new Color(50, 50, 100));
studentBtn.addActionListener(e -> {
    contentPanel.removeAll();
    contentPanel.add(new StudentPanel(), BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
});
driveBtn.setForeground(Color.WHITE);
driveBtn.setBackground(new Color(50, 50, 100));

appBtn.setForeground(Color.WHITE);
appBtn.setBackground(new Color(50, 50, 100));

companyBtn.setForeground(Color.WHITE);
companyBtn.setBackground(new Color(50, 50, 100));
        sidebar.add(studentBtn);
        sidebar.add(driveBtn);
        sidebar.add(appBtn);
        sidebar.add(companyBtn);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());

        JLabel welcome = new JLabel("Welcome to Placement System", JLabel.CENTER);
        contentPanel.add(welcome, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        appBtn.addActionListener(e -> {
            new ApplicationFrame();
        });

        setVisible(true);
    }
}