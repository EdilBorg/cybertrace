package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CTBadge extends JLabel {
    public enum Variant {
        CRITICAL(CTColors.STATUS_CRITICAL),
        HIGH(CTColors.STATUS_HIGH),
        MEDIUM(CTColors.STATUS_MEDIUM),
        LOW(CTColors.STATUS_LOW),
        INFO(CTColors.TEXT_SECONDARY),
        SUCCESS(CTColors.STATUS_SUCCESS),
        WARNING(CTColors.STATUS_WARNING),
        NEUTRAL(CTColors.TEXT_SECONDARY);

        private final Color foreground;

        Variant(Color foreground) {
            this.foreground = foreground;
        }

        public Color foreground() { return foreground; }

        public Color background() {
            if (this == NEUTRAL || this == INFO) return CTColors.BG_SURFACE;
            return CTColors.blend(CTColors.BG_CARD, foreground, 0.15f);
        }

        public Color border() {
            if (this == NEUTRAL || this == INFO) return CTColors.BORDER_SUBTLE;
            return CTColors.blend(CTColors.BG_CARD, foreground, 0.35f);
        }
    }

    private final Variant variant;
    private boolean dot;

    public CTBadge(String text, Variant variant) {
        super(text == null ? "" : text);
        this.variant = variant == null ? Variant.NEUTRAL : variant;
        setFont(CTTypography.caption().deriveFont(Font.BOLD));
        setForeground(this.variant.foreground());
        setOpaque(false);
        setBorder(new EmptyBorder(2, CTSpacing.SPACE_2, 2, CTSpacing.SPACE_2));
        setVerticalAlignment(SwingConstants.CENTER);
        getAccessibleContext().setAccessibleName(getText());
    }

    public CTBadge withDot() {
        dot = true;
        revalidate();
        repaint();
        return this;
    }

    public Variant getVariant() { return variant; }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = fm.stringWidth(getText() == null ? "" : getText());
        Insets insets = getInsets();
        int dotWidth = dot ? 8 + CTSpacing.SPACE_1 : 0;
        return new Dimension(textWidth + insets.left + insets.right + dotWidth,
            Math.max(CTSpacing.BADGE_HEIGHT, fm.getHeight() + insets.top + insets.bottom));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f,
            CTSpacing.RADIUS_SM, CTSpacing.RADIUS_SM);
        g2.setColor(variant.background());
        g2.fill(shape);
        g2.setColor(variant.border());
        g2.setStroke(new BasicStroke(CTSpacing.BORDER_WIDTH));
        g2.draw(shape);

        if (dot) {
            int d = 6;
            int y = (getHeight() - d) / 2;
            g2.setColor(variant.foreground());
            g2.fillOval(getInsets().left, y, d, d);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public void setText(String text) {
        super.setText(text == null ? "" : text);
        if (getAccessibleContext() != null) {
            getAccessibleContext().setAccessibleName(getText());
        }
        revalidate();
    }

    public static CTBadge critical(String text) { return new CTBadge(text, Variant.CRITICAL); }
    public static CTBadge high(String text) { return new CTBadge(text, Variant.HIGH); }
    public static CTBadge medium(String text) { return new CTBadge(text, Variant.MEDIUM); }
    public static CTBadge low(String text) { return new CTBadge(text, Variant.LOW); }
    public static CTBadge info(String text) { return new CTBadge(text, Variant.INFO); }
    public static CTBadge success(String text) { return new CTBadge(text, Variant.SUCCESS).withDot(); }
    public static CTBadge warning(String text) { return new CTBadge(text, Variant.WARNING).withDot(); }
    public static CTBadge neutral(String text) { return new CTBadge(text, Variant.NEUTRAL); }
}
