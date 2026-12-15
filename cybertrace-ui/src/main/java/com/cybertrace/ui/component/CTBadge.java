package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CTBadge extends JLabel {
    public enum Variant {
        CRITICAL(CTColors.STATUS_CRITICAL),
        HIGH(CTColors.STATUS_HIGH),
        MEDIUM(CTColors.STATUS_MEDIUM),
        LOW(CTColors.STATUS_LOW),
        INFO(CTColors.STATUS_INFO),
        SUCCESS(CTColors.STATUS_SUCCESS),
        WARNING(CTColors.STATUS_WARNING),
        NEUTRAL(CTColors.BG_SURFACE, CTColors.TEXT_SECONDARY, CTColors.BORDER_SUBTLE);

        final Color bg;
        final Color fg;
        final Color border;

        Variant(Color bg, Color fg, Color border) { this.bg = bg; this.fg = fg; this.border = border; }
        Variant(Color color) { this(lighten(color, 0.15f), color, null); }

        private static Color lighten(Color color, float factor) {
            int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor));
            int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor));
            int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor));
            return new Color(r, g, b, color.getAlpha());
        }
    }

    public CTBadge(String text, Variant variant) {
        super(text);
        setFont(CTTypography.caption());
        setForeground(variant.fg);
        setBackground(variant.bg);
        setOpaque(true);
        setBorder(new EmptyBorder(CTSpacing.SPACE_0, CTSpacing.SPACE_1, CTSpacing.SPACE_0, CTSpacing.SPACE_1));

        if (variant.border != null) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(variant.border, CTSpacing.BORDER_WIDTH),
                new EmptyBorder(CTSpacing.SPACE_0, CTSpacing.SPACE_1, CTSpacing.SPACE_0, CTSpacing.SPACE_1)
            ));
        }

        setFont(CTTypography.caption());
        setPreferredSize(new Dimension(0, 20));
    }

    public static CTBadge critical(String text) { return new CTBadge(text, Variant.CRITICAL); }
    public static CTBadge high(String text) { return new CTBadge(text, Variant.HIGH); }
    public static CTBadge medium(String text) { return new CTBadge(text, Variant.MEDIUM); }
    public static CTBadge low(String text) { return new CTBadge(text, Variant.LOW); }
    public static CTBadge info(String text) { return new CTBadge(text, Variant.INFO); }
    public static CTBadge success(String text) { return new CTBadge(text, Variant.SUCCESS); }
    public static CTBadge warning(String text) { return new CTBadge(text, Variant.WARNING); }
    public static CTBadge neutral(String text) { return new CTBadge(text, Variant.NEUTRAL); }
}