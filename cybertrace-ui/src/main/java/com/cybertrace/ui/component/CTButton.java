package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class CTButton extends JButton {
    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER, DANGER_INLINE }
    public enum Size { COMPACT, DEFAULT, LARGE, ICON }

    private final Variant variant;
    private Size size = Size.DEFAULT;
    private boolean hover;
    private boolean pressed;
    private boolean keyboardFocus;
    private boolean loading;
    private Timer loadingTimer;
    private int spinnerAngle;

    public CTButton(String text, Variant variant) {
        this(text, null, variant);
    }

    public CTButton(Icon icon, Variant variant) {
        this(null, icon, variant);
        this.size = Size.ICON;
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
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3));
        setIconTextGap(CTSpacing.SPACE_2);
        setForeground(textColor());
        getAccessibleContext().setAccessibleName(getText());

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }
            @Override public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }
            @Override public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                keyboardFocus = true;
                repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                keyboardFocus = false;
                repaint();
            }
        });
    }

    public void setButtonSize(Size size) {
        this.size = size == null ? Size.DEFAULT : size;
        revalidate();
        repaint();
    }

    public Size getButtonSize() { return size; }

    public void setLoading(boolean loading) {
        this.loading = loading;
        setEnabled(!loading);
        if (loading) {
            spinnerAngle = 0;
            if (loadingTimer == null) {
                loadingTimer = new Timer(70, e -> {
                    spinnerAngle = (spinnerAngle + 20) % 360;
                    repaint();
                });
            }
            loadingTimer.start();
        } else if (loadingTimer != null) {
            loadingTimer.stop();
        }
        repaint();
    }

    public boolean isLoading() { return loading; }

    @Override
    public void setText(String text) {
        super.setText(text);
        if (getAccessibleContext() != null) {
            getAccessibleContext().setAccessibleName(text);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension explicit = super.getPreferredSize();
        if (getPreferredSizeSet()) {
            return explicit;
        }
        int height = heightForSize();
        if (size == Size.ICON) {
            return new Dimension(height, height);
        }
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = getText() == null ? 0 : fm.stringWidth(getText());
        int iconWidth = getIcon() == null ? 0 : getIcon().getIconWidth() + CTSpacing.SPACE_2;
        Insets insets = getInsets();
        int width = Math.max(88, textWidth + iconWidth + insets.left + insets.right);
        return new Dimension(width, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    private int heightForSize() {
        return switch (size) {
            case COMPACT -> CTSpacing.BUTTON_HEIGHT_COMPACT;
            case LARGE -> CTSpacing.BUTTON_HEIGHT_LARGE;
            default -> CTSpacing.BUTTON_HEIGHT;
        };
    }

    private boolean getPreferredSizeSet() {
        return isPreferredSizeSet();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = CTSpacing.RADIUS_SM;
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc);

        Color bg = backgroundForState();
        Color border = borderForState();
        Color fg = textColor();

        if (bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fill(shape);
        }
        if (border.getAlpha() > 0) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(CTSpacing.BORDER_WIDTH));
            g2.draw(shape);
        }

        if (keyboardFocus && isFocusOwner() && isEnabled()) {
            g2.setColor(CTColors.FOCUS_RING_SOFT);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, arc, arc));
            g2.setColor(CTColors.FOCUS_RING);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, arc, arc));
        }

        setForeground(fg);
        g2.dispose();

        if (loading) {
            Timer ignored = loadingTimer;
            super.paintComponent(g);
            paintSpinner(g, fg);
        } else {
            super.paintComponent(g);
        }
    }

    private void paintSpinner(Graphics g, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int d = 12;
        int x = 8;
        int y = (getHeight() - d) / 2;
        g2.drawArc(x, y, d, d, spinnerAngle, 250);
        g2.dispose();
    }

    private Color backgroundForState() {
        if (!isEnabled()) {
            return CTColors.BG_SURFACE;
        }
        return switch (variant) {
            case PRIMARY -> pressed ? CTColors.ACCENT_ACTION_PRESSED : hover ? CTColors.ACCENT_ACTION_HOVER : CTColors.ACCENT_ACTION;
            case DANGER -> pressed ? CTColors.ACCENT_DANGER_PRESSED : hover ? CTColors.ACCENT_DANGER_HOVER : CTColors.ACCENT_DANGER;
            case SECONDARY -> pressed ? CTColors.BG_CARD : hover ? CTColors.BG_HOVER : CTColors.BG_SURFACE;
            case GHOST -> pressed ? CTColors.BG_CARD : hover ? CTColors.BG_SURFACE : new Color(0, 0, 0, 0);
            case DANGER_INLINE -> pressed ? CTColors.tint(CTColors.STATUS_CRITICAL, 0.18f)
                : hover ? CTColors.tint(CTColors.STATUS_CRITICAL, 0.12f) : new Color(0, 0, 0, 0);
        };
    }

    private Color borderForState() {
        if (!isEnabled()) return CTColors.BORDER_SUBTLE;
        return switch (variant) {
            case PRIMARY -> backgroundForState();
            case DANGER -> backgroundForState();
            case SECONDARY -> hover ? CTColors.BORDER_HOVER : CTColors.BORDER_SUBTLE;
            case GHOST -> hover ? CTColors.BORDER_SUBTLE : new Color(0, 0, 0, 0);
            case DANGER_INLINE -> CTColors.tint(CTColors.STATUS_CRITICAL, 0.4f);
        };
    }

    private Color textColor() {
        if (!isEnabled()) return CTColors.TEXT_MUTED;
        return switch (variant) {
            case PRIMARY, DANGER -> CTColors.WHITE;
            case DANGER_INLINE -> CTColors.STATUS_CRITICAL;
            default -> CTColors.TEXT_PRIMARY;
        };
    }

    public Variant getVariant() { return variant; }
}
