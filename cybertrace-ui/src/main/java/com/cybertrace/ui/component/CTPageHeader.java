package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;

public class CTPageHeader extends JPanel {
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JPanel actionsPanel;

    public CTPageHeader(String title, String subtitle) {
        setLayout(new BorderLayout(CTSpacing.SPACE_4, 0));
        setOpaque(false);

        titleLabel = new JLabel(title == null ? "" : title);
        titleLabel.setFont(CTTypography.titlePage());
        titleLabel.setForeground(CTColors.TEXT_PRIMARY);

        subtitleLabel = new JLabel(subtitle == null ? "" : subtitle);
        subtitleLabel.setFont(CTTypography.bodySm());
        subtitleLabel.setForeground(CTColors.TEXT_SECONDARY);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        textPanel.add(subtitleLabel);

        actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        actionsPanel.setOpaque(false);

        add(textPanel, BorderLayout.CENTER);
        add(actionsPanel, BorderLayout.EAST);
    }

    public void setTitle(String title) { titleLabel.setText(title == null ? "" : title); }
    public void setSubtitle(String subtitle) { subtitleLabel.setText(subtitle == null ? "" : subtitle); }
    public void addAction(Component component) { actionsPanel.add(component); }
    public JLabel getTitleLabel() { return titleLabel; }
    public JLabel getSubtitleLabel() { return subtitleLabel; }
    public JPanel getActionsPanel() { return actionsPanel; }
}
