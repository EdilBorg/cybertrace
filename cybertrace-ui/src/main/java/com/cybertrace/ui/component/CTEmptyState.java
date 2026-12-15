package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;

public class CTEmptyState extends JPanel {
    private final JLabel titleLabel;
    private final JLabel descriptionLabel;
    private final JPanel actionsPanel;

    public CTEmptyState(String iconName, String title, String description) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_10, CTSpacing.SPACE_6, CTSpacing.SPACE_8, CTSpacing.SPACE_6));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(CTIcon.load(iconName, 36, CTColors.TEXT_SECONDARY));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleLabel = new JLabel(title == null ? "" : title);
        titleLabel.setFont(CTTypography.bodyLg().deriveFont(Font.BOLD));
        titleLabel.setForeground(CTColors.TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        descriptionLabel = new JLabel("<html><div style='text-align:center;width:320px'>" + escape(description) + "</div></html>");
        descriptionLabel.setFont(CTTypography.bodySm());
        descriptionLabel.setForeground(CTColors.TEXT_SECONDARY);
        descriptionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, CTSpacing.SPACE_2, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(iconLabel);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        content.add(descriptionLabel);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(actionsPanel);
        add(content, BorderLayout.NORTH);
    }

    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public void setTitle(String title) { titleLabel.setText(title == null ? "" : title); }
    public void setDescription(String description) {
        descriptionLabel.setText("<html><div style='text-align:center;width:320px'>" + escape(description) + "</div></html>");
    }
    public void addAction(Component component) { actionsPanel.add(component); }
}
