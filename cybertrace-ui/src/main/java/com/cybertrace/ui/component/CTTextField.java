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
    private final JTextField textField;
    private final JLabel label;
    private final JLabel errorLabel;
    private final JLabel iconLabel;
    private boolean hasError = false;
    private boolean focus = false;

    public CTTextField() {
        this(null);
    }

    public CTTextField(String labelText) {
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

        textField = new JTextField();
        textField.setFont(CTTypography.body());
        textField.setBackground(CTColors.BG_CARD);
        textField.setForeground(CTColors.TEXT_PRIMARY);
        textField.setCaretColor(CTColors.ACCENT_RED);
        textField.setSelectionColor(CTColors.ACCENT_RED);
        textField.setSelectedTextColor(Color.WHITE);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        textField.setPreferredSize(new Dimension(300, CTSpacing.INPUT_HEIGHT));
        textField.setFont(CTTypography.body());

        // Add icon label on the left (for search, etc.)
        iconLabel = new JLabel();
        iconLabel.setBorder(new EmptyBorder(0, CTSpacing.SPACE_2, 0, 0));
        iconLabel.setForeground(CTColors.TEXT_MUTED);

        // Wrap text field with icon
        JPanel fieldWrapper = new JPanel(new BorderLayout());
        fieldWrapper.setOpaque(false);
        fieldWrapper.add(textField, BorderLayout.CENTER);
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

        textField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focus = true; repaintBorder(); }
            @Override public void focusLost(FocusEvent e) { focus = false; repaintBorder(); }
        });
    }

    private void repaintBorder() {
        // The text field's border will be updated via its own paint
        textField.repaint();
    }

    public String getText() { return textField.getText().trim(); }
    public void setText(String text) { textField.setText(text); }
    public void setPlaceholder(String placeholder) { textField.setToolTipText(placeholder); }

    public void setError(String error) {
        hasError = error != null && !error.isBlank();
        errorLabel.setText(error != null ? error : "");
        errorLabel.setVisible(hasError);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(hasError ? CTColors.STATUS_CRITICAL : CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH),
            new EmptyBorder(CTSpacing.SPACE_1, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2)
        ));
        textField.repaint();
    }

    public void clearError() { setError(null); }

    public void setIcon(Icon icon) { iconLabel.setIcon(icon); }

    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        textField.setEnabled(enabled);
        textField.setBackground(enabled ? CTColors.BG_CARD : CTColors.BG_SURFACE);
        textField.setForeground(enabled ? CTColors.TEXT_PRIMARY : CTColors.TEXT_MUTED);
    }

    public JTextField getTextField() { return textField; }

    public void addActionListener(java.awt.event.ActionListener listener) {
        textField.addActionListener(listener);
    }

    public void setDocument(javax.swing.text.Document doc) { textField.setDocument(doc); }
}