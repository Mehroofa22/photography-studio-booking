package com.photography.ui;

import com.photography.db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

/**
 * UserBookingFrame for customers to book sessions.
 */
public class UserBookingFrame extends JFrame {
    private int customerId;
    private String customerName;
    private JComboBox<String> cbPackages;
    private JLabel lblPrice, lblDesc;
    private ArrayList<Integer> packageIds = new ArrayList<>();
    private ArrayList<Double> packagePrices = new ArrayList<>();
    private ArrayList<String> packageDescs = new ArrayList<>();

    public UserBookingFrame(int customerId, String customerName) {
        this.customerId = customerId;
        this.customerName = customerName;

        setTitle("Book a Photography Session");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new GridBagLayout());

        JPanel cardPanel = new JPanel(new GridBagLayout());
        UIStyle.styleCardPanel(cardPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitle = UIStyle.createHeader("New Booking Session");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        cardPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel lblPkg = new JLabel("Choose Package");
        UIStyle.styleLabel(lblPkg, true);
        cardPanel.add(lblPkg, gbc);

        cbPackages = new JComboBox<>();
        UIStyle.styleComboBox(cbPackages);
        gbc.gridx = 1;
        cardPanel.add(cbPackages, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblPr = new JLabel("Total Amount");
        UIStyle.styleLabel(lblPr, true);
        cardPanel.add(lblPr, gbc);

        lblPrice = new JLabel("$0.00");
        lblPrice.setFont(UIStyle.FONT_HEADER);
        lblPrice.setForeground(UIStyle.ACCENT);
        gbc.gridx = 1;
        cardPanel.add(lblPrice, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel lblD = new JLabel("Package Description");
        UIStyle.styleLabel(lblD, true);
        lblD.setBorder(new javax.swing.border.EmptyBorder(10, 0, 0, 0));
        cardPanel.add(lblD, gbc);

        lblDesc = new JLabel("---");
        UIStyle.styleLabel(lblDesc, true);
        gbc.gridy = 4;
        cardPanel.add(lblDesc, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);
        JButton btnConfirm = new JButton("Confirm Booking");
        UIStyle.stylePrimaryButton(btnConfirm);

        JButton btnCancel = new JButton("Go Back");

        btnPanel.add(btnCancel);
        btnPanel.add(btnConfirm);

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 0, 10, 0);
        cardPanel.add(btnPanel, gbc);

        add(cardPanel);

        loadPackages();

        cbPackages.addActionListener(e -> updateDetails());
        btnConfirm.addActionListener(e -> processBooking());
        btnCancel.addActionListener(e -> {
            new CustomerDashboardFrame(customerId, customerName).setVisible(true);
            dispose();
        });

        updateDetails();
    }

    private void loadPackages() {
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM Packages")) {
            while (rs.next()) {
                cbPackages.addItem(rs.getString("PACKAGE_NAME"));
                packageIds.add(rs.getInt("PACKAGE_ID"));
                packagePrices.add(rs.getDouble("PRICE"));
                packageDescs.add(rs.getString("DESCRIPTION"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateDetails() {
        int idx = cbPackages.getSelectedIndex();
        if (idx != -1) {
            lblPrice.setText("$" + packagePrices.get(idx));
            lblDesc.setText(packageDescs.get(idx));
        }
    }

    private void processBooking() {
        int idx = cbPackages.getSelectedIndex();
        if (idx == -1)
            return;

        int pkgId = packageIds.get(idx);
        double price = packagePrices.get(idx);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Create Booking
                String bookingSQL = "INSERT INTO Bookings (CUSTOMER_ID, TOTAL_AMOUNT, STATUS) VALUES (?, ?, 'Confirmed')";
                PreparedStatement pstmt = conn.prepareStatement(bookingSQL);
                pstmt.setInt(1, customerId);
                pstmt.setDouble(2, price);
                pstmt.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this,
                        "Booking confirmed! Our team will contact you for photoshoot details.");
                new CustomerDashboardFrame(customerId, customerName).setVisible(true);
                dispose();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Process Failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserBookingFrame(1, "Test").setVisible(true));
    }
}
