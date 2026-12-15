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
    private static final char MASK = '•';

    private final JPasswordField passwordField;
    private final JButton toggleButton;
    private final JLabel errorLabel;
    private boolean showPassword;
    private boolean hasError;

    public CTPasswordField() {
        this(null);
    }

    public CTPasswordField(String labelText) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        if (labelText != null && !labelText.isBlank()) {
            JLabel label = new JLabel(labelText);
            label.setFont(CTTypography.label());
            label.setForeground(CTColors.TEXT_SECONDARY);
            label.setBorder(new EmptyBorder(0, 0, CTSpacing.SPACE_1, 0));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(label);
        }

        passwordField = new JPasswordField();
        passwordField.setFont(CTTypography.mono());
        passwordField.setBackground(CTColors.BG_CARD);
        passwordField.setForeground(CTColors.TEXT_PRIMARY);
        passwordField.setCaretColor(CTColors.ACCENT_RED);
        passwordField.setSelectionColor(CTColors.BG_SURFACE);
        passwordField.setSelectedTextColor(CTColors.TEXT_PRIMARY);
        passwordField.setEchoChar(MASK);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        passwordField.setPreferredSize(new Dimension(280, CTSpacing.INPUT_HEIGHT));

        toggleButton = new JButton(CTIcon.load("eye", 16, CTColors.TEXT_SECONDARY));
        toggleButton.setPreferredSize(new Dimension(32, 32));
        toggleButton.setBorder(new EmptyBorder(0, CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2));
        toggleButton.setContentAreaFilled(false);
        toggleButton.setBorderPainted(false);
        toggleButton.setFocusPainted(false);
        toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleButton.setToolTipText("Mostrar chave");
        toggleButton.getAccessibleContext().setAccessibleName("Mostrar chave");
        toggleButton.addActionListener(e -> togglePasswordVisibility());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(passwordField, BorderLayout.CENTER);
        wrapper.add(toggleButton, BorderLayout.EAST);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(wrapper);

        errorLabel = new JLabel();
        errorLabel.setFont(CTTypography.caption());
        errorLabel.setForeground(CTColors.STATUS_CRITICAL);
        errorLabel.setBorder(new EmptyBorder(CTSpacing.SPACE_1, 0, 0, 0));
        errorLabel.setVisible(false);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(errorLabel);

        passwordField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { updateBorder(); }
            @Override public void focusLost(FocusEvent e) { updateBorder(); }
        });
    }

    private void updateBorder() {
        Color color = hasError ? CTColors.STATUS_CRITICAL
            : passwordField.hasFocus() ? CTColors.ACCENT_RED : CTColors.BORDER_SUBTLE;
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
    }

    private void togglePasswordVisibility() {
        showPassword = !showPassword;
        passwordField.setEchoChar(showPassword ? (char) 0 : MASK);
        Icon icon = CTIcon.load(showPassword ? "eye-off" : "eye", 16, CTColors.TEXT_SECONDARY);
        toggleButton.setIcon(icon);
        String label = showPassword ? "Ocultar chave" : "Mostrar chave";
        toggleButton.setToolTipText(label);
        toggleButton.getAccessibleContext().setAccessibleName(label);
    }

    public boolean isPasswordVisible() { return showPassword; }
    public void setPasswordVisible(boolean visible) {
        if (showPassword != visible) togglePasswordVisibility();
    }

    public String getPassword() { return new String(passwordField.getPassword()).trim(); }
    public void setPassword(String password) { passwordField.setText(password); }
    public void setPlaceholder(String placeholder) { passwordField.putClientProperty("JTextField.placeholderText", placeholder); }

    public void setError(String error) {
        hasError = error != null && !error.isBlank();
        errorLabel.setText(error != null ? error : "");
        errorLabel.setVisible(hasError);
        updateBorder();
        revalidate();
        repaint();
    }

    public void clearError() { setError(null); }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        passwordField.setBackground(enabled ? CTColors.BG_CARD : CTColors.BG_SURFACE);
        passwordField.setForeground(enabled ? CTColors.TEXT_PRIMARY : CTColors.TEXT_MUTED);
        toggleButton.setEnabled(enabled);
    }

    public JPasswordField getPasswordField() { return passwordField; }
}
