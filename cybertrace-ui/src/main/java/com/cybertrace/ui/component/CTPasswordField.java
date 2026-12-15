package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CTPasswordField extends JPanel {
    private final JPasswordField passwordField;
    private final JLabel label;
    private final JLabel errorLabel;
    private final JButton toggleButton;
    private boolean showPassword = false;
    private boolean focus = false;

    public CTPasswordField() {
        this(null);
    }

    public CTPasswordField(String labelText) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        if (labelText != null && !labelText.isBlank()) {
            label = new JLabel(labelText);
            label.setFont(CTTypography.label());
            label.setForeground(CTColors.TEXT_SECONDARY);
            label.setBorder(new EmptyBorder(0, 0, CTSpacing.SPACE_1, 0));
            add(label);
        } else {
            label = null;
        }

        passwordField = new JPasswordField();
        passwordField.setFont(CTTypography.mono());
        passwordField.setBackground(CTColors.BG_CARD);
        passwordField.setForeground(CTColors.TEXT_PRIMARY);
        passwordField.setCaretColor(CTColors.ACCENT_RED);
        passwordField.setSelectionColor(CTColors.ACCENT_RED);
        passwordField.setSelectedTextColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        passwordField.setPreferredSize(new Dimension(300, CTSpacing.INPUT_HEIGHT));

        toggleButton = new JButton("👁");
        toggleButton.setFont(CTTypography.caption());
        toggleButton.setBorder(BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_2, 0, 0));
        toggleButton.setContentAreaFilled(false);
        toggleButton.setFocusPainted(false);
        toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleButton.addActionListener(e -> togglePasswordVisibility());

        JPanel fieldWrapper = new JPanel(new BorderLayout());
        fieldWrapper.setOpaque(false);
        fieldWrapper.add(passwordField, BorderLayout.CENTER);
        fieldWrapper.add(toggleButton, BorderLayout.EAST);
        fieldWrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        fieldWrapper.setPreferredSize(new Dimension(300, CTSpacing.INPUT_HEIGHT));

        add(fieldWrapper);

        errorLabel = new JLabel();
        errorLabel.setFont(CTTypography.caption());
        errorLabel.setForeground(CTColors.STATUS_CRITICAL);
        errorLabel.setBorder(new EmptyBorder(CTSpacing.SPACE_1, 0, 0, 0));
        errorLabel.setVisible(false);
        add(errorLabel);

        passwordField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focus = true; repaintBorder(); }
            @Override public void focusLost(FocusEvent e) { focus = false; repaintBorder(); }
        });
    }

    private void repaintBorder() {
        passwordField.repaint();
    }

    private void togglePasswordVisibility() {
        showPassword = !showPassword;
        passwordField.setEchoChar(showPassword ? (char) 0 : '•');
        toggleButton.setText(showPassword ? "🙈" : "👁");
    }

    public String getPassword() { return new String(passwordField.getPassword()).trim(); }
    public void setPassword(String password) { passwordField.setText(password); }

    public void setError(String error) {
        boolean hasError = error != null && !error.isBlank();
        errorLabel.setText(error != null ? error : "");
        errorLabel.setVisible(hasError);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(hasError ? CTColors.STATUS_CRITICAL : CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        passwordField.repaint();
    }

    public void clearError() { setError(null); }

    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        passwordField.setBackground(enabled ? CTColors.BG_CARD : CTColors.BG_SURFACE);
        passwordField.setForeground(enabled ? CTColors.TEXT_PRIMARY : CTColors.TEXT_MUTED);
        toggleButton.setEnabled(enabled);
    }
}