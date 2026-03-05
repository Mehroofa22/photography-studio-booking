package com.photography;

import com.photography.ui.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * 
 * Main entry point for the Photography Studio Booking System.
 * This class launches the LoginFrame.
 */
public class Main {
    public static void main(String[] args) {
        // Set Look and Feel and Custom Styling
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // Apply custom styling overrides
            com.photography.ui.UIStyle.setupGlobalUI();
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        // Launch the Login Frame
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
