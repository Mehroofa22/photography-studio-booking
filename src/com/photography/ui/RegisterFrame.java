package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * RegisterFrame for new customer sign-up.
 */
public class RegisterFrame extends JFrame {
    private JTextField txtName, txtEmail, txtPhone, txtAddress, txtUsername;
    private JPasswordField txtPassword;
    private JButton btnRegister, btnBack;

    public RegisterFrame() {
        setTitle("Customer Registration");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new GridBagLayout());

        JPanel cardPanel = new JPanel(new GridBagLayout());
        UIStyle.styleCardPanel(cardPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitle = UIStyle.createHeader("Create Account");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        cardPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel lblName = new JLabel("Full Name");
        UIStyle.styleLabel(lblName, false);
        cardPanel.add(lblName, gbc);
        txtName = new JTextField(15);
        UIStyle.styleTextField(txtName);
        gbc.gridx = 1;
        cardPanel.add(txtName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblEmail = new JLabel("Email");
        UIStyle.styleLabel(lblEmail, false);
        cardPanel.add(lblEmail, gbc);
        txtEmail = new JTextField(15);
        UIStyle.styleTextField(txtEmail);
        gbc.gridx = 1;
        cardPanel.add(txtEmail, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel lblPhone = new JLabel("Phone");
        UIStyle.styleLabel(lblPhone, false);
        cardPanel.add(lblPhone, gbc);
        txtPhone = new JTextField(15);
        UIStyle.styleTextField(txtPhone);
        gbc.gridx = 1;
        cardPanel.add(txtPhone, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel lblAddress = new JLabel("Address");
        UIStyle.styleLabel(lblAddress, false);
        cardPanel.add(lblAddress, gbc);
        txtAddress = new JTextField(15);
        UIStyle.styleTextField(txtAddress);
        gbc.gridx = 1;
        cardPanel.add(txtAddress, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel lblUser = new JLabel("Username");
        UIStyle.styleLabel(lblUser, false);
        cardPanel.add(lblUser, gbc);
        txtUsername = new JTextField(15);
        UIStyle.styleTextField(txtUsername);
        gbc.gridx = 1;
        cardPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel lblPass = new JLabel("Password");
        UIStyle.styleLabel(lblPass, false);
        cardPanel.add(lblPass, gbc);
        txtPassword = new JPasswordField(15);
        UIStyle.styleTextField(txtPassword);
        gbc.gridx = 1;
        cardPanel.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);
        btnRegister = new JButton("Register");
        UIStyle.stylePrimaryButton(btnRegister);

        btnBack = new JButton("Back to Login");

        btnPanel.add(btnBack);
        btnPanel.add(btnRegister);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 0, 10, 0);
        cardPanel.add(btnPanel, gbc);

        add(cardPanel);

        btnRegister.addActionListener(e -> registerCustomer());
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    private void registerCustomer() {
        String query = "INSERT INTO Customers (FULL_NAME, EMAIL, PHONE_NUMBER, ADDRESS, USER_LOGIN, USER_PASS) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtEmail.getText());
            pstmt.setString(3, txtPhone.getText());
            pstmt.setString(4, txtAddress.getText());
            pstmt.setString(5, txtUsername.getText());
            pstmt.setString(6, new String(txtPassword.getPassword()));
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
            new LoginFrame().setVisible(true);
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterFrame().setVisible(true));
    }
}
