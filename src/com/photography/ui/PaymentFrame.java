package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * PaymentFrame for managing payments.
 */
public class PaymentFrame extends JFrame {
    private JTextField txtID, txtBookingID, txtAmount, txtMethod;
    private JTable table;
    private DefaultTableModel tableModel;

    public PaymentFrame() {
        setTitle("Manage Payments - Admin");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(20, 30, 10, 30));
        headerPanel.add(UIStyle.createHeader("Payment Management"), BorderLayout.WEST);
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

        JLabel lblBook = new JLabel("Booking ID");
        UIStyle.styleLabel(lblBook, false);
        formPanel.add(lblBook);
        txtBookingID = new JTextField();
        UIStyle.styleTextField(txtBookingID);
        formPanel.add(txtBookingID);

        JLabel lblAmt = new JLabel("Amount ($)");
        UIStyle.styleLabel(lblAmt, false);
        formPanel.add(lblAmt);
        txtAmount = new JTextField();
        UIStyle.styleTextField(txtAmount);
        formPanel.add(txtAmount);

        JLabel lblMethod = new JLabel("Payment Method");
        UIStyle.styleLabel(lblMethod, false);
        formPanel.add(lblMethod);
        txtMethod = new JTextField();
        UIStyle.styleTextField(txtMethod);
        txtMethod.setToolTipText("Cash, Card, or Online");
        formPanel.add(txtMethod);

        txtID = new JTextField();
        txtID.setVisible(false);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(formWrapper, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Booking ID", "Date", "Amount", "Method" }, 0);
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JButton btnAdd = new JButton("Record Payment");
        UIStyle.stylePrimaryButton(btnAdd);

        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnBack = new JButton("Back");

        actionPanel.add(btnBack);
        actionPanel.add(btnRefresh);
        actionPanel.add(btnDelete);
        actionPanel.add(btnAdd);
        add(actionPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtID.setText(table.getValueAt(row, 0).toString());
                txtBookingID.setText(table.getValueAt(row, 1).toString());
                txtAmount.setText(table.getValueAt(row, 3).toString());
                txtMethod.setText(table.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(e -> addPayment());
        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this payment record?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                deletePayment();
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
                ResultSet rs = stmt.executeQuery("SELECT * FROM Payments ORDER BY PAYMENT_ID")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PAYMENT_ID"));
                row.add(rs.getInt("BOOKING_ID"));
                row.add(rs.getDate("PAYMENT_DATE"));
                row.add(rs.getDouble("AMOUNT"));
                row.add(rs.getString("PAYMENT_METHOD"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addPayment() {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Payments (BOOKING_ID, AMOUNT, PAYMENT_METHOD) VALUES (?, ?, ?)")) {
            pstmt.setInt(1, Integer.parseInt(txtBookingID.getText()));
            pstmt.setDouble(2, Double.parseDouble(txtAmount.getText()));
            pstmt.setString(3, txtMethod.getText());
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deletePayment() {
        if (txtID.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Payments WHERE PAYMENT_ID=?")) {
            pstmt.setInt(1, Integer.parseInt(txtID.getText()));
            pstmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentFrame().setVisible(true));
    }
}
