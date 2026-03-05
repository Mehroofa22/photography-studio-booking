package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * CustomerFrame for managing customers (Admin Side).
 */
public class CustomerFrame extends JFrame {
    private JTextField txtID, txtName, txtEmail, txtPhone, txtAddress, txtUser, txtPass;
    private JTable table;
    private DefaultTableModel tableModel;

    public CustomerFrame() {
        setTitle("Manage Customers - Admin");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Customer Management"), BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content (Form and Table)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UIStyle.BG_PRIMARY);
        centerPanel.setBorder(new javax.swing.border.EmptyBorder(10, 30, 20, 30));

        // Form Panel
        JPanel formWrapper = new JPanel(new BorderLayout());
        UIStyle.styleCardPanel(formWrapper);

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 15, 15));
        formPanel.setOpaque(false);

        JLabel lblName = new JLabel("Full Name");
        UIStyle.styleLabel(lblName, false);
        formPanel.add(lblName);
        txtName = new JTextField();
        UIStyle.styleTextField(txtName);
        formPanel.add(txtName);

        JLabel lblEmail = new JLabel("Email Address");
        UIStyle.styleLabel(lblEmail, false);
        formPanel.add(lblEmail);
        txtEmail = new JTextField();
        UIStyle.styleTextField(txtEmail);
        formPanel.add(txtEmail);

        JLabel lblPhone = new JLabel("Phone Number");
        UIStyle.styleLabel(lblPhone, false);
        formPanel.add(lblPhone);
        txtPhone = new JTextField();
        UIStyle.styleTextField(txtPhone);
        formPanel.add(txtPhone);

        JLabel lblUser = new JLabel("Username");
        UIStyle.styleLabel(lblUser, false);
        formPanel.add(lblUser);
        txtUser = new JTextField();
        UIStyle.styleTextField(txtUser);
        formPanel.add(txtUser);

        JLabel lblPass = new JLabel("Password");
        UIStyle.styleLabel(lblPass, false);
        formPanel.add(lblPass);
        txtPass = new JTextField();
        UIStyle.styleTextField(txtPass);
        formPanel.add(txtPass);

        JLabel lblAddress = new JLabel("Address");
        UIStyle.styleLabel(lblAddress, false);
        formPanel.add(lblAddress);
        txtAddress = new JTextField();
        UIStyle.styleTextField(txtAddress);
        formPanel.add(txtAddress);

        txtID = new JTextField();
        txtID.setVisible(false); // Hide ID field but keep for logic

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Email", "Phone", "User" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnUpdate = new JButton("Update Account");
        UIStyle.stylePrimaryButton(btnUpdate);

        JButton btnDelete = new JButton("Delete Account");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnBack = new JButton("Back");

        actionPanel.add(btnBack);
        actionPanel.add(btnRefresh);
        actionPanel.add(btnDelete);
        actionPanel.add(btnUpdate);
        add(actionPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtID.setText(table.getValueAt(row, 0).toString());
                loadSpecificCustomer(Integer.parseInt(txtID.getText()));
            }
        });

        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deleteCustomer();
        });
        btnRefresh.addActionListener(e -> loadData());
        btnBack.addActionListener(e -> {
            new DashboardFrame().setVisible(true);
            dispose();
        });

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT CUSTOMER_ID, FULL_NAME, EMAIL, PHONE_NUMBER, USER_LOGIN FROM Customers ORDER BY CUSTOMER_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("CUSTOMER_ID"));
                row.add(rs.getString("FULL_NAME"));
                row.add(rs.getString("EMAIL"));
                row.add(rs.getString("PHONE_NUMBER"));
                row.add(rs.getString("USER_LOGIN"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadSpecificCustomer(int id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Customers WHERE CUSTOMER_ID = ?")) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                txtName.setText(rs.getString("FULL_NAME"));
                txtEmail.setText(rs.getString("EMAIL"));
                txtPhone.setText(rs.getString("PHONE_NUMBER"));
                txtAddress.setText(rs.getString("ADDRESS"));
                txtUser.setText(rs.getString("USER_LOGIN"));
                txtPass.setText(rs.getString("USER_PASS"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateCustomer() {
        if (txtID.getText().isEmpty())
            return;
        String query = "UPDATE Customers SET FULL_NAME=?, EMAIL=?, PHONE_NUMBER=?, ADDRESS=?, USER_LOGIN=?, USER_PASS=? WHERE CUSTOMER_ID=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtEmail.getText());
            pstmt.setString(3, txtPhone.getText());
            pstmt.setString(4, txtAddress.getText());
            pstmt.setString(5, txtUser.getText());
            pstmt.setString(6, txtPass.getText());
            pstmt.setInt(7, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile Updated!");
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteCustomer() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Customers WHERE CUSTOMER_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Deleted!");
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerFrame().setVisible(true));
    }
}
