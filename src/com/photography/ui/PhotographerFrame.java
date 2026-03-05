package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * PhotographerFrame for managing photographers (CRUD).
 */
public class PhotographerFrame extends JFrame {
    private JTextField txtID, txtName, txtSpecialization, txtPhone;
    private JComboBox<String> cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public PhotographerFrame() {
        setTitle("Manage Photographers - Admin");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Photographer Management"), BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UIStyle.BG_PRIMARY);
        centerPanel.setBorder(new javax.swing.border.EmptyBorder(10, 30, 20, 30));

        // Form Section
        JPanel formWrapper = new JPanel(new BorderLayout());
        UIStyle.styleCardPanel(formWrapper);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        formPanel.setOpaque(false);

        JLabel lblName = new JLabel("Full Name");
        UIStyle.styleLabel(lblName, false);
        formPanel.add(lblName);
        txtName = new JTextField();
        UIStyle.styleTextField(txtName);
        formPanel.add(txtName);

        JLabel lblSpec = new JLabel("Specialization");
        UIStyle.styleLabel(lblSpec, false);
        formPanel.add(lblSpec);
        txtSpecialization = new JTextField();
        UIStyle.styleTextField(txtSpecialization);
        formPanel.add(txtSpecialization);

        JLabel lblPhone = new JLabel("Phone Number");
        UIStyle.styleLabel(lblPhone, false);
        formPanel.add(lblPhone);
        txtPhone = new JTextField();
        UIStyle.styleTextField(txtPhone);
        formPanel.add(txtPhone);

        JLabel lblStatus = new JLabel("Status");
        UIStyle.styleLabel(lblStatus, false);
        formPanel.add(lblStatus);
        cbStatus = new JComboBox<>(new String[] { "Available", "Busy", "On Leave" });
        UIStyle.styleComboBox(cbStatus);
        formPanel.add(cbStatus);

        txtID = new JTextField();
        txtID.setVisible(false);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Specialization", "Phone", "Status" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnAdd = new JButton("Add Photographer");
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
                txtSpecialization.setText(table.getValueAt(row, 2).toString());
                txtPhone.setText(table.getValueAt(row, 3).toString());
                cbStatus.setSelectedItem(table.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(e -> addPhotographer());
        btnUpdate.addActionListener(e -> updatePhotographer());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this photographer?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deletePhotographer();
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
                ResultSet rs = stmt.executeQuery("SELECT * FROM Photographers ORDER BY PHOTOGRAPHER_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PHOTOGRAPHER_ID"));
                row.add(rs.getString("FULL_NAME"));
                row.add(rs.getString("SPECIALIZATION"));
                row.add(rs.getString("PHONE_NUMBER"));
                row.add(rs.getString("STATUS"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void addPhotographer() {
        String query = "INSERT INTO Photographers (FULL_NAME, SPECIALIZATION, PHONE_NUMBER, STATUS) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtSpecialization.getText());
            pstmt.setString(3, txtPhone.getText());
            pstmt.setString(4, cbStatus.getSelectedItem().toString());
            pstmt.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updatePhotographer() {
        if (txtID.getText().isEmpty())
            return;
        String query = "UPDATE Photographers SET FULL_NAME=?, SPECIALIZATION=?, PHONE_NUMBER=?, STATUS=? WHERE PHOTOGRAPHER_ID=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtName.getText());
            pstmt.setString(2, txtSpecialization.getText());
            pstmt.setString(3, txtPhone.getText());
            pstmt.setString(4, cbStatus.getSelectedItem().toString());
            pstmt.setInt(5, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deletePhotographer() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Photographers WHERE PHOTOGRAPHER_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PhotographerFrame().setVisible(true));
    }
}
