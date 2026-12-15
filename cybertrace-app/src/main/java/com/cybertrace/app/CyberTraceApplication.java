package com.cybertrace.app;

import com.cybertrace.app.di.Module;
import com.cybertrace.ui.theme.CTTheme;

import javax.swing.*;
import java.awt.*;

public class CyberTraceApplication {
    public static void main(String[] args) {
        // 1. Initialize logging (handled by logback.xml)

        // 2. Install theme + font
        CTTheme.install();
        CTTheme.applyCustomColors();

        // 3. Show splash screen
        SplashScreen splash = SplashScreen.getSplashScreen();
        if (splash != null) {
            Graphics2D g = splash.createGraphics();
            if (g != null) {
                g.setColor(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
                g.fillRect(0, 0, splash.getSize().width, splash.getSize().height);
                g.setColor(com.cybertrace.ui.theme.CTColors.ACCENT_RED);
                g.setFont(new Font("JetBrains Mono", Font.BOLD, 24));
                g.drawString("CyberTrace", 40, 40);
                g.dispose();
                splash.update();
            }
        }

        // 4. Run on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                Module module = new Module();

                // Show main frame
                module.mainFrame.setVisible(true);

                // Add shutdown hook
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    module.shutdown();
                }));

            } catch (Exception e) {
                System.err.println("Failed to start CyberTrace: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Erro ao iniciar CyberTrace: " + e.getMessage(),
                    "CyberTrace - Erro",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}