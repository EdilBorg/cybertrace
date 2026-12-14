package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

public class CTTabbedPane extends JTabbedPane {
    public CTTabbedPane() {
        setUI(new CTTabbedPaneUI());
        setFont(CTTypography.body());
        setBackground(CTColors.BG_PRIMARY);
        setForeground(CTColors.TEXT_SECONDARY);
        setFocusable(false);
    }

    private static class CTTabbedPaneUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0, 0, 0, 0);
            tabInsets = new Insets(CTSpacing.SPACE_2, CTSpacing.SPACE_4, CTSpacing.SPACE_2, CTSpacing.SPACE_4);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabRunOverlay = 0;
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isSelected) {
                // Selected tab: transparent background with bottom accent line
                g2.setColor(CTColors.ACCENT_RED);
                g2.fillRect(x, y + h - 2, w, 2);
            } else {
                // Hover effect handled by rollover
            }
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            // No border
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex, String title, TextLayout textLayout, int x, int y, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color textColor = isSelected ? CTColors.TEXT_PRIMARY : CTColors.TEXT_SECONDARY;
            g2.setColor(textColor);
            g2.setFont(CTTypography.body());
            super.paintText(g2, tabPlacement, CTTypography.body(), g2.getFontMetrics(CTTypography.body()), tabIndex, title, textLayout, x, y, isSelected);
            g2.dispose();
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // No focus ring
        }
    }
}