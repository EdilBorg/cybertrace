package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class CTToast {
    public enum Type { INFO, SUCCESS, WARNING, ERROR }

    private static final Queue<CTToast> QUEUE = new ConcurrentLinkedQueue<>();
    private static final int MAX_TOASTS = 3;

    public static void show(Window owner, String message, Type type) {
        show(owner, message, type, null, null, 5000);
    }

    public static void show(Window owner, String message, Type type, String actionText, ActionListener action) {
        show(owner, message, type, actionText, action, 5000);
    }

    public static void show(Window owner, String message, Type type, String actionText,
                            ActionListener action, int duration) {
        if (owner == null) return;
        while (QUEUE.size() >= MAX_TOASTS) {
            CTToast old = QUEUE.poll();
            if (old != null) old.dispose();
        }
        CTToast toast = new CTToast(owner, message, type, actionText, action, duration);
        QUEUE.add(toast);
        toast.showToast();
    }

    private final Window owner;
    private final JWindow window;
    private final Timer slideTimer;
    private float slideProgress;
    private boolean showing = true;

    private CTToast(Window owner, String message, Type type, String actionText,
                    ActionListener action, int duration) {
        this.owner = owner;

        window = new JWindow(owner);
        window.setBackground(new Color(0, 0, 0, 0));
        window.setAlwaysOnTop(true);
        window.setFocusableWindowState(false);

        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_3, 0));
        panel.setBackground(CTColors.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor(type), CTSpacing.BORDER_WIDTH),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_2)
        ));

        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        content.setOpaque(false);
        JLabel icon = new JLabel(icon(type));
        content.add(icon);
        JLabel label = new JLabel(message == null ? "" : message);
        label.setFont(CTTypography.body());
        label.setForeground(CTColors.TEXT_PRIMARY);
        content.add(label);
        panel.add(content, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_1, 0));
        actions.setOpaque(false);
        if (actionText != null && action != null) {
            JButton actionButton = new JButton(actionText);
            actionButton.setFont(CTTypography.label());
            actionButton.setForeground(CTColors.ACCENT_RED);
            actionButton.setContentAreaFilled(false);
            actionButton.setFocusPainted(false);
            actionButton.addActionListener(e -> {
                action.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "toast_action"));
                dismiss();
            });
            actions.add(actionButton);
        }
        JButton close = new JButton(CTIcon.load("close", 12, CTColors.TEXT_SECONDARY));
        close.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        close.setContentAreaFilled(false);
        close.setFocusPainted(false);
        close.setToolTipText("Fechar");
        close.getAccessibleContext().setAccessibleName("Fechar notificação");
        close.addActionListener(e -> dismiss());
        actions.add(close);
        panel.add(actions, BorderLayout.EAST);

        window.setContentPane(panel);
        window.pack();
        window.setSize(Math.max(320, window.getWidth()), Math.max(44, window.getHeight()));
        positionWindow();

        slideTimer = new Timer(16, e -> {
            if (showing) {
                slideProgress = Math.min(1f, slideProgress + 0.1f);
                if (slideProgress >= 1f) ((Timer) e.getSource()).stop();
            } else {
                slideProgress = Math.max(0f, slideProgress - 0.1f);
                if (slideProgress <= 0f) {
                    ((Timer) e.getSource()).stop();
                    window.dispose();
                    QUEUE.remove(CTToast.this);
                }
            }
            reposition();
        });
        slideTimer.setInitialDelay(0);

        Timer dismissTimer = new Timer(duration, e -> {
            ((Timer) e.getSource()).stop();
            dismiss();
        });
        dismissTimer.setRepeats(false);
        dismissTimer.start();
    }

    private void showToast() {
        window.setVisible(true);
        slideTimer.start();
    }

    private void dismiss() {
        if (!showing) return;
        showing = false;
        slideTimer.start();
    }

    private void positionWindow() {
        if (owner == null) return;
        Rectangle bounds = owner.getBounds();
        int x = bounds.x + bounds.width - window.getWidth() - CTSpacing.SPACE_4;
        int y = bounds.y + bounds.height - window.getHeight() - CTSpacing.SPACE_4
            - QUEUE.size() * (window.getHeight() + CTSpacing.SPACE_2);
        window.setLocation(x, y);
    }

    private void reposition() {
        if (owner == null) return;
        Rectangle bounds = owner.getBounds();
        int x = (int) (bounds.x + bounds.width - window.getWidth() - CTSpacing.SPACE_4 - (1 - slideProgress) * 400);
        int y = bounds.y + bounds.height - window.getHeight() - CTSpacing.SPACE_4
            - QUEUE.size() * (window.getHeight() + CTSpacing.SPACE_2);
        window.setLocation(x, y);
    }

    private void dispose() {
        QUEUE.remove(this);
        window.dispose();
    }

    private static Icon icon(Type type) {
        return switch (type) {
            case SUCCESS -> CTIcon.load("check-circle", 16, CTColors.STATUS_SUCCESS);
            case ERROR -> CTIcon.load("x-circle", 16, CTColors.STATUS_CRITICAL);
            case WARNING -> CTIcon.load("alert-triangle", 16, CTColors.STATUS_WARNING);
            default -> CTIcon.load("info", 16, CTColors.TEXT_SECONDARY);
        };
    }

    private static Color borderColor(Type type) {
        return switch (type) {
            case SUCCESS -> CTColors.STATUS_SUCCESS;
            case ERROR -> CTColors.STATUS_CRITICAL;
            case WARNING -> CTColors.STATUS_WARNING;
            default -> CTColors.BORDER_SUBTLE;
        };
    }
}
