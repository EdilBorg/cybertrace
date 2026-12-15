package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CTToast {
    public enum Type { INFO, SUCCESS, WARNING, ERROR }

    private static final java.util.Queue<CTToast> queue = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final int MAX_TOASTS = 5;

    public static void show(Window owner, String message, Type type) {
        show(owner, message, type, null, null, 5000);
    }

    public static void show(Window owner, String message, Type type, String actionText, ActionListener action) {
        show(owner, message, type, actionText, action, 5000);
    }

    public static void show(Window owner, String message, Type type, String actionText, ActionListener action, int duration) {
        if (owner == null) return;

        // Remove old toasts if queue is full
        while (queue.size() >= MAX_TOASTS) {
            CTToast old = queue.poll();
            if (old != null) old.dispose();
        }

        CTToast toast = new CTToast(owner, message, type, actionText, action, duration);
        queue.add(toast);
        toast.show();
    }

    private final Window owner;
    private final JWindow window;
    private final Timer slideTimer;
    private float slideProgress = 0f;
    private boolean showing = true;

    private CTToast(Window owner, String message, Type type, String actionText, ActionListener action, int duration) {
        this.owner = owner;

        window = new JWindow(owner);
        window.setBackground(new Color(0, 0, 0, 0));
        window.setAlwaysOnTop(true);
        window.setFocusableWindowState(false);

        JPanel toastPanel = new JPanel(new BorderLayout());
        toastPanel.setBackground(CTColors.BG_CARD);
        toastPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(getBorderColor(type), CTSpacing.BORDER_WIDTH),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4)
        ));

        // Icon and message
        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        content.setOpaque(false);

        JLabel iconLabel = new JLabel(getIcon(type));
        iconLabel.setForeground(getIconColor(type));
        content.add(iconLabel);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(CTTypography.body());
        messageLabel.setForeground(CTColors.TEXT_PRIMARY);
        content.add(messageLabel);

        // Action button
        JButton actionButton = null;
        if (actionText != null && action != null) {
            actionButton = new JButton(actionText);
            actionButton.setFont(CTTypography.label());
            actionButton.setForeground(CTColors.ACCENT_RED);
            actionButton.setContentAreaFilled(false);
            actionButton.setBorderPainted(false);
            actionButton.setFocusPainted(false);
            actionButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            actionButton.addActionListener(e -> {
                action.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "toast_action"));
                dismiss();
            });
        }

        JPanel mainPanel = new JPanel(new BorderLayout(CTSpacing.SPACE_3, 0));
        mainPanel.setOpaque(false);
        mainPanel.add(content, BorderLayout.CENTER);
        if (actionButton != null) mainPanel.add(actionButton, BorderLayout.EAST);

        toastPanel.add(mainPanel, BorderLayout.CENTER);

        // Close button
        JButton closeButton = new JButton("✕");
        closeButton.setFont(CTTypography.caption());
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setForeground(CTColors.TEXT_MUTED);
        closeButton.addActionListener(e -> dismiss());
        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { ((JButton)e.getSource()).setForeground(CTColors.TEXT_PRIMARY); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { ((JButton)e.getSource()).setForeground(CTColors.TEXT_MUTED); }
        });
        toastPanel.add(closeButton, BorderLayout.EAST);

        window.setContentPane(toastPanel);
        window.pack();

        // Position at bottom-right of owner
        positionWindow();

        // Slide in animation
        slideTimer = new Timer(16, e -> {
            if (showing) {
                slideProgress += 0.1f;
                if (slideProgress >= 1f) {
                    slideProgress = 1f;
                    ((Timer) e.getSource()).stop();
                }
                reposition();
            } else {
                slideProgress -= 0.1f;
                if (slideProgress <= 0f) {
                    slideProgress = 0f;
                    ((Timer) e.getSource()).stop();
                    window.dispose();
                    queue.remove(CTToast.this);
                }
                reposition();
            }
        });
        slideTimer.setInitialDelay(0);

        // Auto-dismiss
        Timer dismissTimer = new Timer(duration, e -> {
            ((Timer) e.getSource()).stop();
            dismiss();
        });
        dismissTimer.setRepeats(false);
        dismissTimer.start();
    }

    private void show() {
        window.setVisible(true);
        slideTimer.start();
    }

    private void dismiss() {
        if (!showing) return;
        showing = false;
        slideTimer.start();
    }

    private void reposition() {
        if (owner == null) return;
        Rectangle bounds = owner.getBounds();
        int x = (int) (bounds.x + bounds.width - window.getWidth() - CTSpacing.SPACE_4 - (1 - slideProgress) * 400);
        int y = (int) (bounds.y + bounds.height - window.getHeight() - CTSpacing.SPACE_4 - queue.size() * (window.getHeight() + CTSpacing.SPACE_2));
        window.setLocation(x, y);
    }

    private void positionWindow() {
        if (owner == null) return;
        Rectangle bounds = owner.getBounds();
        int x = bounds.x + bounds.width - window.getWidth() - CTSpacing.SPACE_4;
        int y = bounds.y + bounds.height - window.getHeight() - CTSpacing.SPACE_4 - queue.size() * (window.getHeight() + CTSpacing.SPACE_2);
        window.setLocation(x, y);
    }

    private void dispose() {
        queue.remove(this);
        window.dispose();
    }

    private static Icon getIcon(Type type) {
        return switch (type) {
            case SUCCESS -> CTIcon.load("check-circle", 16, CTColors.STATUS_SUCCESS);
            case ERROR -> CTIcon.load("x-circle", 16, CTColors.STATUS_CRITICAL);
            case WARNING -> CTIcon.load("alert-triangle", 16, CTColors.STATUS_WARNING);
            default -> CTIcon.load("info", 16, CTColors.STATUS_INFO);
        };
    }

    private static Color getIconColor(Type type) {
        return switch (type) {
            case SUCCESS -> CTColors.STATUS_SUCCESS;
            case ERROR -> CTColors.STATUS_CRITICAL;
            case WARNING -> CTColors.STATUS_WARNING;
            default -> CTColors.STATUS_INFO;
        };
    }

    private static Color getBorderColor(Type type) {
        return switch (type) {
            case SUCCESS -> CTColors.STATUS_SUCCESS;
            case ERROR -> CTColors.STATUS_CRITICAL;
            case WARNING -> CTColors.STATUS_WARNING;
            default -> CTColors.STATUS_INFO;
        };
    }
}