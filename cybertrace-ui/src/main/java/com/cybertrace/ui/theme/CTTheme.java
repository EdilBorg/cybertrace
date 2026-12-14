package com.cybertrace.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.awt.GraphicsEnvironment;

public class CTTheme {
    public static void install() {
        FlatDarkLaf.setup();

        // Customize FlatLaf defaults
        UIManager.put("Button.arc", CTSpacing.RADIUS_SM);
        UIManager.put("TextComponent.arc", CTSpacing.RADIUS_SM);
        UIManager.put("Component.arc", CTSpacing.RADIUS_MD);
        UIManager.put("Table.rowHeight", CTSpacing.TABLE_ROW_HEIGHT);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("TableHeader.font", CTTypography.headingSm());
        UIManager.put("Table.font", CTTypography.body());
        UIManager.put("Label.font", CTTypography.body());
        UIManager.put("Button.font", CTTypography.button());
        UIManager.put("TextField.font", CTTypography.body());
        UIManager.put("PasswordField.font", CTTypography.mono());
        UIManager.put("ComboBox.font", CTTypography.body());
        UIManager.put("TabbedPane.font", CTTypography.body());
        UIManager.put("ToolTip.font", CTTypography.caption());
        UIManager.put("ProgressBar.arc", 2);
        UIManager.put("ScrollBar.width", 8);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.trackInsets", new Insets(0, 0, 0, 0));

        // Register JetBrains Mono if available
        try {
            var stream = CTTheme.class.getResourceAsStream("/fonts/JetBrainsMono-Regular.ttf");
            if (stream != null) {
                Font jetBrains = Font.createFont(Font.TRUETYPE_FONT, stream);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(jetBrains);
            }
        } catch (Exception e) {
            // Font not available, will use fallback
        }

        // Override default font for monospace
        UIManager.put("Monospaced", CTTypography.mono());
    }

    public static void applyCustomColors() {
        UIManager.put("Panel.background", CTColors.BG_PRIMARY);
        UIManager.put("Panel.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("OptionPane.background", CTColors.BG_CARD);
        UIManager.put("OptionPane.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("OptionPane.messageForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("OptionPane.border", BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE));
        UIManager.put("Button.background", CTColors.BG_SURFACE);
        UIManager.put("Button.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("Button.select", CTColors.ACCENT_RED);
        UIManager.put("Button.disabledText", CTColors.TEXT_MUTED);
        UIManager.put("TextField.background", CTColors.BG_CARD);
        UIManager.put("TextField.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", CTColors.ACCENT_RED);
        UIManager.put("TextField.selectionBackground", CTColors.ACCENT_RED);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextField.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("PasswordField.background", CTColors.BG_CARD);
        UIManager.put("PasswordField.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("Table.background", CTColors.BG_PRIMARY);
        UIManager.put("Table.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("Table.gridColor", CTColors.BORDER_SUBTLE);
        UIManager.put("Table.selectionBackground", CTColors.ACCENT_RED);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", CTColors.BG_SIDEBAR);
        UIManager.put("TableHeader.foreground", CTColors.TEXT_SECONDARY);
        UIManager.put("List.background", CTColors.BG_CARD);
        UIManager.put("List.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", CTColors.ACCENT_RED);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("TabbedPane.background", CTColors.BG_PRIMARY);
        UIManager.put("TabbedPane.foreground", CTColors.TEXT_SECONDARY);
        UIManager.put("TabbedPane.selectedBackground", CTColors.BG_PRIMARY);
        UIManager.put("TabbedPane.selectedForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("TabbedPane.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("ProgressBar.background", CTColors.BG_SURFACE);
        UIManager.put("ProgressBar.foreground", CTColors.ACCENT_RED);
        UIManager.put("ScrollBar.background", CTColors.BG_PRIMARY);
        UIManager.put("ScrollBar.thumb", CTColors.BORDER_SUBTLE);
        UIManager.put("ToolTip.background", CTColors.BG_CARD);
        UIManager.put("ToolTip.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("ToolTip.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("Separator.foreground", CTColors.BORDER_SUBTLE);
    }

    public static void applyGlobalFont(Font font) {
        // Apply font to all UIManager defaults that use fonts
        for (Object key : UIManager.getDefaults().keySet()) {
            if (key instanceof String && ((String) key).endsWith(".font")) {
                UIManager.put(key, font);
            }
        }
    }
}