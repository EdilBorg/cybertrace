package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CTTabbedPane extends JTabbedPane {
    public CTTabbedPane() {
        setUI(new CTTabbedPaneUI());
        setFont(CTTypography.body());
        setBackground(CTColors.BG_PRIMARY);
        setForeground(CTColors.TEXT_SECONDARY);
        setFocusable(true);
        setRequestFocusEnabled(true);
        getAccessibleContext().setAccessibleName("Separadores");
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
        protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
            return Math.max(CTSpacing.TAB_HEIGHT, super.calculateTabHeight(tabPlacement, tabIndex, fontHeight));
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected) {
                g2.setColor(CTColors.ACCENT_RED);
                g2.fillRect(x, y + h - 2, w, 2);
            }
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
                                 String title, Rectangle textRect, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color textColor = !tabPane.isEnabledAt(tabIndex) ? CTColors.TEXT_MUTED
                : isSelected ? CTColors.TEXT_PRIMARY : CTColors.TEXT_SECONDARY;
            g2.setColor(textColor);
            g2.setFont(CTTypography.body());
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                                           Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            if (tabIndex < 0 || tabIndex >= rects.length || !tabPane.hasFocus()) return;
            Rectangle r = rects[tabIndex];
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CTColors.FOCUS_RING);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 5, r.height - 5,
                CTSpacing.RADIUS_SM, CTSpacing.RADIUS_SM));
            g2.dispose();
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            g.setColor(CTColors.BORDER_SUBTLE);
            g.drawLine(0, tabPane.getHeight() - 1, tabPane.getWidth(), tabPane.getHeight() - 1);
        }
    }
}
