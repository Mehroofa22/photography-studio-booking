package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * PhotoshootDetailsFrame for managing photoshoot specifics.
 */
public class PhotoshootDetailsFrame extends JFrame {
    private JTextField txtID, txtBookingID, txtPhotographerID, txtPackageID, txtDate, txtLocation;
    private JTable table;
    private DefaultTableModel tableModel;

    public PhotoshootDetailsFrame() {
        setTitle("Photoshoot Details Management - Admin");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Photoshoot Scheduling"), BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UIStyle.BG_PRIMARY);
        centerPanel.setBorder(new javax.swing.border.EmptyBorder(10, 30, 20, 30));

        // Form Section
        JPanel formWrapper = new JPanel(new BorderLayout());
        UIStyle.styleCardPanel(formWrapper);

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 15, 15));
        formPanel.setOpaque(false);

        JLabel lblBook = new JLabel("Booking ID");
        UIStyle.styleLabel(lblBook, false);
        formPanel.add(lblBook);
        txtBookingID = new JTextField();
        UIStyle.styleTextField(txtBookingID);
        formPanel.add(txtBookingID);

        JLabel lblPhotog = new JLabel("Photographer ID");
        UIStyle.styleLabel(lblPhotog, false);
        formPanel.add(lblPhotog);
        txtPhotographerID = new JTextField();
        UIStyle.styleTextField(txtPhotographerID);
        formPanel.add(txtPhotographerID);

        JLabel lblPack = new JLabel("Package ID");
        UIStyle.styleLabel(lblPack, false);
        formPanel.add(lblPack);
        txtPackageID = new JTextField();
        UIStyle.styleTextField(txtPackageID);
        formPanel.add(txtPackageID);

        JLabel lblDate = new JLabel("Date (YYYY-MM-DD)");
        UIStyle.styleLabel(lblDate, false);
        formPanel.add(lblDate);
        txtDate = new JTextField();
        UIStyle.styleTextField(txtDate);
        formPanel.add(txtDate);

        JLabel lblLoc = new JLabel("Location");
        UIStyle.styleLabel(lblLoc, false);
        formPanel.add(lblLoc);
        txtLocation = new JTextField();
        UIStyle.styleTextField(txtLocation);
        formPanel.add(txtLocation);

        txtID = new JTextField();
        txtID.setVisible(false);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[] { "ID", "Booking ID", "Photog ID", "Pkg ID", "Date", "Location" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnAdd = new JButton("Schedule Photoshoot");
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
                txtBookingID.setText(table.getValueAt(row, 1).toString());
                txtPhotographerID.setText(table.getValueAt(row, 2).toString());
                txtPackageID.setText(table.getValueAt(row, 3).toString());
                txtDate.setText(table.getValueAt(row, 4).toString());
                txtLocation.setText(table.getValueAt(row, 5).toString());
            }
        });

        btnAdd.addActionListener(e -> addDetail());
        btnUpdate.addActionListener(e -> updateDetail());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this photoshoot schedule?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deleteDetail();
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
                ResultSet rs = stmt.executeQuery("SELECT * FROM PhotoshootDetails ORDER BY DETAIL_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("DETAIL_ID"));
                row.add(rs.getInt("BOOKING_ID"));
                row.add(rs.getInt("PHOTOGRAPHER_ID"));
                row.add(rs.getInt("PACKAGE_ID"));
                row.add(rs.getDate("PHOTOSHOOT_DATE"));
                row.add(rs.getString("LOCATION"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void addDetail() {
        String query = "INSERT INTO PhotoshootDetails (BOOKING_ID, PHOTOGRAPHER_ID, PACKAGE_ID, PHOTOSHOOT_DATE, LOCATION) VALUES (?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, Integer.parseInt(txtBookingID.getText()));
            pstmt.setInt(2, Integer.parseInt(txtPhotographerID.getText()));
            pstmt.setInt(3, Integer.parseInt(txtPackageID.getText()));
            pstmt.setString(4, txtDate.getText());
            pstmt.setString(5, txtLocation.getText());
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateDetail() {
        if (txtID.getText().isEmpty())
            return;
        String query = "UPDATE PhotoshootDetails SET BOOKING_ID=?, PHOTOGRAPHER_ID=?, PACKAGE_ID=?, PHOTOSHOOT_DATE=TO_DATE(?, 'YYYY-MM-DD'), LOCATION=? WHERE DETAIL_ID=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, Integer.parseInt(txtBookingID.getText()));
            pstmt.setInt(2, Integer.parseInt(txtPhotographerID.getText()));
            pstmt.setInt(3, Integer.parseInt(txtPackageID.getText()));
            pstmt.setString(4, txtDate.getText());
            pstmt.setString(5, txtLocation.getText());
            pstmt.setInt(6, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteDetail() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM PhotoshootDetails WHERE DETAIL_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PhotoshootDetailsFrame().setVisible(true));
    }
}
