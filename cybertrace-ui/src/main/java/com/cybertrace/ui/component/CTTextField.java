package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CTTextField extends JPanel {
    private final PlaceholderTextField textField;
    private final JLabel errorLabel;
    private final JLabel leadingIcon;
    private boolean hasError;

    public CTTextField() {
        this(null);
    }

    public CTTextField(String labelText) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        if (labelText != null && !labelText.isBlank()) {
            JLabel label = new JLabel(labelText);
            label.setFont(CTTypography.label());
            label.setForeground(CTColors.TEXT_SECONDARY);
            label.setBorder(new EmptyBorder(0, 0, CTSpacing.SPACE_1, 0));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(label);
        }

        textField = new PlaceholderTextField();
        textField.setFont(CTTypography.body());
        textField.setBackground(CTColors.BG_CARD);
        textField.setForeground(CTColors.TEXT_PRIMARY);
        textField.setCaretColor(CTColors.ACCENT_RED);
        textField.setSelectionColor(CTColors.BG_SURFACE);
        textField.setSelectedTextColor(CTColors.TEXT_PRIMARY);
        textField.setPreferredSize(new Dimension(280, CTSpacing.INPUT_HEIGHT));
        textField.setMinimumSize(new Dimension(120, CTSpacing.INPUT_HEIGHT));
        textField.setBorder(fieldBorder(false, false));

        leadingIcon = new JLabel();
        leadingIcon.setBorder(new EmptyBorder(0, CTSpacing.SPACE_2, 0, 0));
        leadingIcon.setVisible(false);

        JPanel fieldWrapper = new JPanel(new BorderLayout());
        fieldWrapper.setOpaque(false);
        fieldWrapper.add(leadingIcon, BorderLayout.WEST);
        fieldWrapper.add(textField, BorderLayout.CENTER);
        fieldWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(fieldWrapper);

        errorLabel = new JLabel();
        errorLabel.setFont(CTTypography.caption());
        errorLabel.setForeground(CTColors.STATUS_CRITICAL);
        errorLabel.setBorder(new EmptyBorder(CTSpacing.SPACE_1, 0, 0, 0));
        errorLabel.setVisible(false);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(errorLabel);

        textField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { updateBorder(); }
            @Override public void focusLost(FocusEvent e) { updateBorder(); }
        });
    }

    private javax.swing.border.Border fieldBorder(boolean error, boolean focused) {
        Color color = error ? CTColors.STATUS_CRITICAL : focused ? CTColors.ACCENT_RED : CTColors.BORDER_SUBTLE;
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        );
    }

    private void updateBorder() {
        textField.setBorder(fieldBorder(hasError, textField.hasFocus()));
        textField.repaint();
    }

    public String getText() { return textField.getText().trim(); }
    public void setText(String text) { textField.setText(text); }
    public void setPlaceholder(String placeholder) { textField.setPlaceholder(placeholder); }
    public String getPlaceholder() { return textField.getPlaceholder(); }

    public void setError(String error) {
        hasError = error != null && !error.isBlank();
        errorLabel.setText(error != null ? error : "");
        errorLabel.setVisible(hasError);
        updateBorder();
        revalidate();
        repaint();
    }

    public void clearError() { setError(null); }

    public void setIcon(Icon icon) {
        leadingIcon.setIcon(icon);
        leadingIcon.setVisible(icon != null);
        leadingIcon.setBorder(new EmptyBorder(0, CTSpacing.SPACE_2, 0, CTSpacing.SPACE_1));
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        textField.setEnabled(enabled);
        textField.setBackground(enabled ? CTColors.BG_CARD : CTColors.BG_SURFACE);
        textField.setForeground(enabled ? CTColors.TEXT_PRIMARY : CTColors.TEXT_MUTED);
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(Integer.MAX_VALUE, pref.height);
    }

    public JTextField getTextField() { return textField; }

    public void addActionListener(java.awt.event.ActionListener listener) {
        textField.addActionListener(listener);
    }

    public void setDocument(javax.swing.text.Document doc) { textField.setDocument(doc); }

    public static CTTextField search(String placeholder) {
        CTTextField field = new CTTextField();
        field.setPlaceholder(placeholder);
        field.setIcon(CTIcon.load("search", 16, CTColors.TEXT_SECONDARY));
        return field;
    }

    private static class PlaceholderTextField extends JTextField {
        private String placeholder = "";

        void setPlaceholder(String placeholder) {
            this.placeholder = placeholder == null ? "" : placeholder;
            repaint();
        }

        String getPlaceholder() { return placeholder; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty() || placeholder.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(CTColors.TEXT_PLACEHOLDER);
            g2.setFont(getFont());
            Insets insets = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, insets.left, y);
            g2.dispose();
        }
    }
}
