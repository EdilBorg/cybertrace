package com.cybertrace.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;

public final class CTTheme {
    private static boolean installed;

    public static void install() {
        if (installed) {
            applyCustomColors();
            return;
        }
        FlatDarkLaf.setup();
        installed = true;

        UIManager.put("Button.arc", CTSpacing.RADIUS_SM);
        UIManager.put("TextComponent.arc", CTSpacing.RADIUS_SM);
        UIManager.put("Component.arc", CTSpacing.RADIUS_MD);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", CTColors.ACCENT_RED);
        UIManager.put("Component.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("Component.disabledBorderColor", CTColors.BORDER_SUBTLE);

        UIManager.put("Table.rowHeight", CTSpacing.TABLE_ROW_HEIGHT);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("TableHeader.height", CTSpacing.TABLE_HEADER_HEIGHT);
        UIManager.put("TableHeader.font", CTTypography.headingSm());
        UIManager.put("TableHeader.background", CTColors.BG_SIDEBAR);
        UIManager.put("TableHeader.foreground", CTColors.TEXT_SECONDARY);
        UIManager.put("Table.font", CTTypography.body());
        UIManager.put("Table.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("Table.selectionForeground", CTColors.TEXT_PRIMARY);

        UIManager.put("Label.font", CTTypography.body());
        UIManager.put("Button.font", CTTypography.button());
        UIManager.put("TextField.font", CTTypography.body());
        UIManager.put("PasswordField.font", CTTypography.mono());
        UIManager.put("ComboBox.font", CTTypography.body());
        UIManager.put("TabbedPane.font", CTTypography.body());
        UIManager.put("ToolTip.font", CTTypography.caption());
        UIManager.put("Spinner.font", CTTypography.body());
        UIManager.put("CheckBox.font", CTTypography.body());
        UIManager.put("RadioButton.font", CTTypography.body());

        UIManager.put("ProgressBar.arc", 2);
        UIManager.put("ProgressBar.foreground", CTColors.ACCENT_RED);
        UIManager.put("ProgressBar.background", CTColors.BG_SURFACE);
        UIManager.put("ScrollBar.width", 8);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.trackInsets", new Insets(0, 0, 0, 0));
        UIManager.put("ScrollBar.background", CTColors.BG_PRIMARY);
        UIManager.put("ScrollBar.thumb", CTColors.BORDER_SUBTLE);
        UIManager.put("ScrollPane.background", CTColors.BG_PRIMARY);
        UIManager.put("Viewport.background", CTColors.BG_PRIMARY);
        UIManager.put("ToolTip.background", CTColors.BG_CARD);
        UIManager.put("ToolTip.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("ToolTip.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("ToolTip.maximumSize", new Dimension(320, 0));
        UIManager.put("PopupMenu.background", CTColors.BG_CARD);
        UIManager.put("PopupMenu.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("ComboBox.background", CTColors.BG_CARD);
        UIManager.put("ComboBox.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("ComboBox.selectionForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("CheckBox.background", CTColors.BG_CARD);
        UIManager.put("RadioButton.background", CTColors.BG_CARD);
        UIManager.put("OptionPane.messageForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("Separator.foreground", CTColors.BORDER_SUBTLE);
        UIManager.put("Panel.background", CTColors.BG_PRIMARY);
        UIManager.put("Label.foreground", CTColors.TEXT_PRIMARY);

        try (var stream = CTTheme.class.getResourceAsStream("/fonts/JetBrainsMono-Regular.ttf")) {
            if (stream != null) {
                Font jetBrains = Font.createFont(Font.TRUETYPE_FONT, stream);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(jetBrains);
            }
        } catch (Exception ignored) {
        }

        UIManager.put("Monospaced", CTTypography.mono());
        applyCustomColors();
        FlatLaf.updateUI();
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
        UIManager.put("Button.hoverBackground", CTColors.BG_HOVER);
        UIManager.put("Button.pressedBackground", CTColors.BG_CARD);
        UIManager.put("Button.disabledText", CTColors.TEXT_MUTED);
        UIManager.put("Button.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("TextField.background", CTColors.BG_CARD);
        UIManager.put("TextField.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("TextField.placeholderForeground", CTColors.TEXT_PLACEHOLDER);
        UIManager.put("TextField.caretForeground", CTColors.ACCENT_RED);
        UIManager.put("TextField.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("TextField.selectionForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("TextField.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("TextField.focusedBorderColor", CTColors.ACCENT_RED);
        UIManager.put("PasswordField.background", CTColors.BG_CARD);
        UIManager.put("PasswordField.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", CTColors.ACCENT_RED);
        UIManager.put("PasswordField.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("PasswordField.selectionForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("Table.background", CTColors.BG_CARD);
        UIManager.put("Table.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("Table.gridColor", CTColors.BORDER_ROW);
        UIManager.put("Table.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("Table.selectionForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("TableHeader.background", CTColors.BG_SIDEBAR);
        UIManager.put("TableHeader.foreground", CTColors.TEXT_SECONDARY);
        UIManager.put("List.background", CTColors.BG_CARD);
        UIManager.put("List.foreground", CTColors.TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", CTColors.BG_SURFACE);
        UIManager.put("List.selectionForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("TabbedPane.background", CTColors.BG_PRIMARY);
        UIManager.put("TabbedPane.foreground", CTColors.TEXT_SECONDARY);
        UIManager.put("TabbedPane.selectedBackground", CTColors.BG_PRIMARY);
        UIManager.put("TabbedPane.selectedForeground", CTColors.TEXT_PRIMARY);
        UIManager.put("TabbedPane.borderColor", CTColors.BORDER_SUBTLE);
        UIManager.put("TabbedPane.focusColor", CTColors.ACCENT_RED);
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
        for (Object key : UIManager.getDefaults().keySet()) {
            if (key instanceof String name && name.endsWith(".font")
                && !name.startsWith("TableHeader") && !name.startsWith("Monospaced")
                && !name.startsWith("PasswordField")) {
                UIManager.put(key, font);
            }
        }
    }

    private CTTheme() {}
}
