package com.photography.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * DashboardFrame for system navigation.
 */
public class DashboardFrame extends JFrame {
    public DashboardFrame() {
        setTitle("Photography Studio - Admin Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_PRIMARY);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIStyle.BG_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(30, 40, 10, 40));

        JLabel lblHeader = UIStyle.createHeader("Admin Dashboard");
        headerPanel.add(lblHeader, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        headerPanel.add(btnLogout, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Buttons Panel (Grid)
        JPanel panelButtons = new JPanel(new GridLayout(2, 3, 20, 20));
        panelButtons.setBackground(UIStyle.BG_PRIMARY);
        panelButtons.setBorder(new EmptyBorder(20, 40, 40, 40));

        String[] buttonLabels = {
                "Manage Customers", "Manage Photographers", "Manage Packages",
                "Manage Bookings", "Manage Photoshoots", "Manage Payments"
        };

        JButton[] buttons = new JButton[buttonLabels.length];
        for (int i = 0; i < buttonLabels.length; i++) {
            buttons[i] = new JButton(buttonLabels[i]);
            UIStyle.stylePrimaryButton(buttons[i]);
            panelButtons.add(buttons[i]);
        }

        add(panelButtons, BorderLayout.CENTER);

        // Action Listeners
        buttons[0].addActionListener(e -> {
            new CustomerFrame().setVisible(true);
            dispose();
        });
        buttons[1].addActionListener(e -> {
            new PhotographerFrame().setVisible(true);
            dispose();
        });
        buttons[2].addActionListener(e -> {
            new PackageFrame().setVisible(true);
            dispose();
        });
        buttons[3].addActionListener(e -> {
            new BookingFrame().setVisible(true);
            dispose();
        });
        buttons[4].addActionListener(e -> {
            new PhotoshootDetailsFrame().setVisible(true);
            dispose();
        });
        buttons[5].addActionListener(e -> {
            new PaymentFrame().setVisible(true);
            dispose();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}
