package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;

public class CTErrorState extends JPanel {
    private final JLabel messageLabel;
    private final JPanel actionsPanel;

    public CTErrorState(String title, String message, Runnable retry) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        JLabel titleLabel = new JLabel(title == null ? "Não foi possível carregar" : title);
        titleLabel.setFont(CTTypography.bodyLg().deriveFont(Font.BOLD));
        titleLabel.setForeground(CTColors.TEXT_PRIMARY);
        titleLabel.setIcon(CTIcon.load("alert-circle", 20, CTColors.STATUS_CRITICAL));
        titleLabel.setIconTextGap(CTSpacing.SPACE_2);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        messageLabel = new JLabel(message == null ? "" : message);
        messageLabel.setFont(CTTypography.bodySm());
        messageLabel.setForeground(CTColors.TEXT_SECONDARY);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, CTSpacing.SPACE_2, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        if (retry != null) {
            CTButton retryButton = new CTButton("Tentar novamente", CTButton.Variant.SECONDARY);
            retryButton.addActionListener(e -> retry.run());
            actionsPanel.add(retryButton);
        }

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        add(messageLabel);
        add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        add(actionsPanel);
        add(Box.createVerticalGlue());
    }

    public void setMessage(String message) { messageLabel.setText(message == null ? "" : message); }
    public void addAction(Component component) { actionsPanel.add(component); }
}
