package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * BookingFrame for managing bookings.
 */
public class BookingFrame extends JFrame {
    private JTextField txtID, txtCustomerID, txtAmount;
    private JComboBox<String> cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public BookingFrame() {
        setTitle("Manage Bookings - Admin");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Booking Management"), BorderLayout.WEST);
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

        JLabel lblCust = new JLabel("Customer ID");
        UIStyle.styleLabel(lblCust, false);
        formPanel.add(lblCust);
        txtCustomerID = new JTextField();
        UIStyle.styleTextField(txtCustomerID);
        formPanel.add(txtCustomerID);

        JLabel lblAmt = new JLabel("Total Amount ($)");
        UIStyle.styleLabel(lblAmt, false);
        formPanel.add(lblAmt);
        txtAmount = new JTextField();
        UIStyle.styleTextField(txtAmount);
        formPanel.add(txtAmount);

        JLabel lblStatus = new JLabel("Status");
        UIStyle.styleLabel(lblStatus, false);
        formPanel.add(lblStatus);
        cbStatus = new JComboBox<>(new String[] { "Pending", "Confirmed", "Completed", "Cancelled" });
        UIStyle.styleComboBox(cbStatus);
        formPanel.add(cbStatus);

        txtID = new JTextField();
        txtID.setVisible(false);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Customer ID", "Date", "Amount", "Status" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnAdd = new JButton("Add Booking");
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
                txtCustomerID.setText(table.getValueAt(row, 1).toString());
                txtAmount.setText(table.getValueAt(row, 3).toString());
                cbStatus.setSelectedItem(table.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(e -> addBooking());
        btnUpdate.addActionListener(e -> updateBooking());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this booking?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deleteBooking();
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
                ResultSet rs = stmt.executeQuery("SELECT * FROM Bookings ORDER BY BOOKING_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("BOOKING_ID"));
                row.add(rs.getInt("CUSTOMER_ID"));
                row.add(rs.getDate("BOOKING_DATE"));
                row.add(rs.getDouble("TOTAL_AMOUNT"));
                row.add(rs.getString("STATUS"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addBooking() {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Bookings (CUSTOMER_ID, TOTAL_AMOUNT, STATUS) VALUES (?, ?, ?)")) {
            pstmt.setInt(1, Integer.parseInt(txtCustomerID.getText()));
            pstmt.setDouble(2, Double.parseDouble(txtAmount.getText()));
            pstmt.setString(3, cbStatus.getSelectedItem().toString());
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateBooking() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                        "UPDATE Bookings SET CUSTOMER_ID=?, TOTAL_AMOUNT=?, STATUS=? WHERE BOOKING_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtCustomerID.getText()));
            pstmt.setDouble(2, Double.parseDouble(txtAmount.getText()));
            pstmt.setString(3, cbStatus.getSelectedItem().toString());
            pstmt.setInt(4, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteBooking() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Bookings WHERE BOOKING_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingFrame().setVisible(true));
    }
}
