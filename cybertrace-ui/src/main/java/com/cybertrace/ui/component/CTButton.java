package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class CTButton extends JButton {
    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Variant variant;
    private boolean hover = false;
    private boolean pressed = false;
    private boolean focus = false;

    public CTButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        init();
    }

    public CTButton(Icon icon, Variant variant) {
        super(icon);
        this.variant = variant;
        init();
    }

    public CTButton(String text, Icon icon, Variant variant) {
        super(text, icon);
        this.variant = variant;
        init();
    }

    private void init() {
        setFont(CTTypography.button());
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(100, CTSpacing.BUTTON_HEIGHT));
        setMinimumSize(new Dimension(80, CTSpacing.BUTTON_HEIGHT));

        // Colors based on variant
        updateColors();

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (isEnabled()) { hover = true; repaint(); }
            }
            @Override public void mouseExited(MouseEvent e) {
                hover = false; pressed = false; repaint();
            }
            @Override public void mousePressed(MouseEvent e) {
                if (isEnabled()) { pressed = true; repaint(); }
            }
            @Override public void mouseReleased(MouseEvent e) {
                pressed = false; repaint();
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focus = true; repaint(); }
            @Override public void focusLost(FocusEvent e) { focus = false; repaint(); }
        });
    }

    private void updateColors() {
        // Background colors handled in paintComponent
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = CTSpacing.RADIUS_SM;

        // Determine colors based on state and variant
        Color bg, fg, border;

        if (!isEnabled()) {
            bg = CTColors.BG_SURFACE;
            fg = CTColors.TEXT_MUTED;
            border = CTColors.BORDER_SUBTLE;
        } else if (variant == Variant.PRIMARY || variant == Variant.DANGER) {
            Color base = variant == Variant.DANGER ? CTColors.STATUS_CRITICAL : CTColors.ACCENT_RED;
            bg = pressed ? base.darker() : (hover ? base.brighter() : base);
            fg = Color.WHITE;
            border = bg;
        } else if (variant == Variant.SECONDARY) {
            bg = pressed ? CTColors.BG_PRIMARY : (hover ? CTColors.BG_CARD : CTColors.BG_SURFACE);
            fg = CTColors.TEXT_PRIMARY;
            border = CTColors.BORDER_SUBTLE;
        } else { // GHOST
            bg = pressed ? CTColors.BG_PRIMARY : (hover ? CTColors.BG_SURFACE : new Color(0, 0, 0, 0));
            fg = CTColors.TEXT_PRIMARY;
            border = hover ? CTColors.BORDER_SUBTLE : new Color(0, 0, 0, 0);
        }

        // Draw background
        Shape shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, CTSpacing.RADIUS_SM, CTSpacing.RADIUS_SM);
        g2.setColor(bg);
        g2.fill(shape);

        // Draw border
        if (border.getAlpha() > 0) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(CTSpacing.BORDER_WIDTH));
            g2.draw(shape);
        }

        // Draw focus ring
        if (focus && isEnabled()) {
            g2.setColor(CTColors.FOCUS_RING);
            g2.setStroke(new BasicStroke(2));
            Shape focusShape = new RoundRectangle2D.Float(-1, -1, w + 1, h + 1, CTSpacing.RADIUS_SM + 1, CTSpacing.RADIUS_SM + 1);
            g2.draw(focusShape);
        }

        // Draw text/icon
        g2.setColor(fg);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (w - fm.stringWidth(getText())) / 2;
        int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), textX, textY);

        // Draw icon if present
        if (getIcon() != null) {
            int iconX = (w - getIcon().getIconWidth()) / 2;
            int iconY = (h - getIcon().getIconHeight()) / 2;
            getIcon().paintIcon(this, g2, iconX, iconY);
        }

        g2.dispose();
        super.paintComponent(g);
    }

    public Variant getVariant() { return variant; }
}