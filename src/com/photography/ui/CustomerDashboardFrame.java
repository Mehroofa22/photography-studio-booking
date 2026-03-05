package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * CustomerDashboardFrame for logged-in customers.
 */
public class CustomerDashboardFrame extends JFrame {
    private int customerId;
    private String fullName;
    private JTable bookingTable;
    private DefaultTableModel tableModel;

    public CustomerDashboardFrame(int customerId, String fullName) {
        this.customerId = customerId;
        this.fullName = fullName;

        setTitle("Customer Portal - " + fullName);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new javax.swing.border.EmptyBorder(30, 40, 10, 40));

        JLabel lblWelcome = UIStyle.createHeader("Welcome back, " + fullName);
        headerPanel.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        headerPanel.add(btnLogout, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UIStyle.BG_PRIMARY);
        centerPanel.setBorder(new javax.swing.border.EmptyBorder(10, 40, 30, 40));

        // Booking History Card
        JPanel tableWrapper = new JPanel(new BorderLayout());
        UIStyle.styleCardPanel(tableWrapper);
        tableWrapper.setBorder(BorderFactory.createCompoundBorder(
                tableWrapper.getBorder(),
                BorderFactory.createTitledBorder(null, "Your Booking History",
                        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                        javax.swing.border.TitledBorder.DEFAULT_POSITION,
                        UIStyle.FONT_HEADER, UIStyle.ACCENT)));

        tableModel = new DefaultTableModel(new String[] { "Booking ID", "Date", "Amount", "Status" }, 0);
        bookingTable = new JTable(tableModel);
        UIStyle.styleTable(bookingTable);

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        tableWrapper.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(tableWrapper, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        actionPanel.setBackground(UIStyle.BG_PRIMARY);
        actionPanel.setBorder(new javax.swing.border.EmptyBorder(0, 40, 20, 40));

        JButton btnNewBooking = new JButton("Book New Session");
        UIStyle.stylePrimaryButton(btnNewBooking);

        JButton btnRefresh = new JButton("Refresh Status");

        actionPanel.add(btnRefresh);
        actionPanel.add(btnNewBooking);
        add(actionPanel, BorderLayout.SOUTH);

        btnNewBooking.addActionListener(e -> {
            new UserBookingFrame(customerId, fullName).setVisible(true);
            dispose();
        });
        btnRefresh.addActionListener(e -> loadBookings());

        loadBookings();
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn
                        .prepareStatement("SELECT * FROM Bookings WHERE CUSTOMER_ID = ? ORDER BY BOOKING_ID DESC")) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("BOOKING_ID"));
                row.add(rs.getDate("BOOKING_DATE"));
                row.add(rs.getDouble("TOTAL_AMOUNT"));
                row.add(rs.getString("STATUS"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // For testing - would usually come from Login
        SwingUtilities.invokeLater(() -> new CustomerDashboardFrame(1, "Test User").setVisible(true));
    }
}
