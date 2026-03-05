package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * LoginFrame for Admin and Customer authentication.
 */
public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnRegister, btnExit;

    public LoginFrame() {
        setTitle("Photography Studio - Login");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new GridBagLayout());

        JPanel cardPanel = new JPanel(new GridBagLayout());
        UIStyle.styleCardPanel(cardPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = UIStyle.createHeader("Photography Studio");
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        cardPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblUser = new JLabel("Username");
        UIStyle.styleLabel(lblUser, true);
        cardPanel.add(lblUser, gbc);

        txtUsername = new JTextField(15);
        UIStyle.styleTextField(txtUsername);
        gbc.gridy = 2;
        cardPanel.add(txtUsername, gbc);

        gbc.gridy = 3;
        JLabel lblPass = new JLabel("Password");
        UIStyle.styleLabel(lblPass, true);
        cardPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField(15);
        UIStyle.styleTextField(txtPassword);
        gbc.gridy = 4;
        cardPanel.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setOpaque(false);
        btnLogin = new JButton("Login");
        UIStyle.stylePrimaryButton(btnLogin);

        btnRegister = new JButton("Register");
        btnExit = new JButton("Exit");

        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);
        btnPanel.add(btnExit);

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 10, 10, 10);
        cardPanel.add(btnPanel, gbc);

        add(cardPanel);

        btnLogin.addActionListener(e -> attemptLogin());
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void attemptLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // Check Admin
        if (username.equals("admin") && password.equals("admin123")) {
            JOptionPane.showMessageDialog(this, "Admin Login Successful!");
            new DashboardFrame().setVisible(true);
            dispose();
            return;
        }

        // Check Customer Table
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT CUSTOMER_ID, FULL_NAME FROM Customers WHERE USER_LOGIN=? AND USER_PASS=?")) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int customerId = rs.getInt("CUSTOMER_ID");
                String fullName = rs.getString("FULL_NAME");
                JOptionPane.showMessageDialog(this, "Welcome " + fullName + "!");
                new CustomerDashboardFrame(customerId, fullName).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
