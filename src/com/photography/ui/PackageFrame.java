package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * PackageFrame for managing photography packages (CRUD).
 */
public class PackageFrame extends JFrame {
    private JTextField txtID, txtName, txtPrice;
    private JTextArea txtDesc;
    private JTable table;
    private DefaultTableModel tableModel;

    public PackageFrame() {
        setTitle("Manage Packages - Admin");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Photography Packages"), BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UIStyle.BG_PRIMARY);
        centerPanel.setBorder(new javax.swing.border.EmptyBorder(10, 30, 20, 30));

        // Form Section
        JPanel formWrapper = new JPanel(new BorderLayout());
        UIStyle.styleCardPanel(formWrapper);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblName = new JLabel("Package Name");
        UIStyle.styleLabel(lblName, false);
        formPanel.add(lblName, gbc);
        txtName = new JTextField();
        UIStyle.styleTextField(txtName);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel lblPrice = new JLabel("Price ($)");
        UIStyle.styleLabel(lblPrice, false);
        formPanel.add(lblPrice, gbc);
        txtPrice = new JTextField();
        UIStyle.styleTextField(txtPrice);
        gbc.gridx = 1;
        formPanel.add(txtPrice, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblDesc = new JLabel("Description");
        UIStyle.styleLabel(lblDesc, false);
        formPanel.add(lblDesc, gbc);
        txtDesc = new JTextArea(3, 20);
        txtDesc.setFont(UIStyle.FONT_NORMAL);
        txtDesc.setBackground(UIStyle.BG_SECONDARY);
        txtDesc.setForeground(UIStyle.TEXT_PRIMARY);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(txtDesc), gbc);

        txtID = new JTextField();
        txtID.setVisible(false);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Price", "Description" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnAdd = new JButton("Add Package");
        UIStyle.stylePrimaryButton(btnAdd);

        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnBack = new JButton("Back");

        actionPanel.add(btnBack);
        actionPanel.add(btnRefresh);
        actionPanel.add(btnDelete);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnAdd);
        add(actionPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtID.setText(table.getValueAt(row, 0).toString());
                txtName.setText(table.getValueAt(row, 1).toString());
                txtPrice.setText(table.getValueAt(row, 2).toString());
                txtDesc.setText(table.getValueAt(row, 3).toString());
            }
        });

        btnAdd.addActionListener(e -> addPackage());
        btnUpdate.addActionListener(e -> updatePackage());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this package?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deletePackage();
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
                ResultSet rs = stmt.executeQuery("SELECT * FROM Packages ORDER BY PACKAGE_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PACKAGE_ID"));
                row.add(rs.getString("PACKAGE_NAME"));
                row.add(rs.getDouble("PRICE"));
                row.add(rs.getString("DESCRIPTION"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addPackage() {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn
                        .prepareStatement("INSERT INTO Packages (PACKAGE_NAME, DESCRIPTION, PRICE) VALUES (?, ?, ?)")) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtDesc.getText());
            pstmt.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updatePackage() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                        "UPDATE Packages SET PACKAGE_NAME=?, DESCRIPTION=?, PRICE=? WHERE PACKAGE_ID=?")) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtDesc.getText());
            pstmt.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pstmt.setInt(4, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deletePackage() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Packages WHERE PACKAGE_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PackageFrame().setVisible(true));
    }
}
