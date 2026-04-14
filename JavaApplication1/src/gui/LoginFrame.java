/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import com.google.gson.*;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class LoginFrame extends JFrame {

    JTextField emailField, urlField;
    JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Login");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));

        urlField = new JTextField("http://localhost:5000");
        emailField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginBtn = new JButton("Login");

        panel.add(new JLabel("Base URL:"));
        panel.add(urlField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginBtn);

        add(panel);

        loginBtn.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                try {
                    ApiClient.setBaseUrl(urlField.getText());

                    String json = "{ \"email\":\"" + emailField.getText() +
                            "\", \"password\":\"" + new String(passwordField.getPassword()) + "\" }";

                    Map<String, Object> res = ApiClient.post("/api/v1/auth/login", json);

                    int status = (int) res.get("status");
                    String body = (String) res.get("body");

                    if (status == 200) {
                        JsonObject obj = JsonParser.parseString(body).getAsJsonObject();

                        String token = obj.get("token").getAsString();
                        String role = obj.get("user").getAsJsonObject().get("role").getAsString();

                        ApiClient.setToken(token);

                        SwingUtilities.invokeLater(() -> {
                            if ("company".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role)) {
                                new CompanyFrame();
                            } else {
                                new MainFrame();
                            }
                            dispose();
                        });

                    } else {
                        JOptionPane.showMessageDialog(null, body);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
                return null;
            }
        }.execute();
    }
}