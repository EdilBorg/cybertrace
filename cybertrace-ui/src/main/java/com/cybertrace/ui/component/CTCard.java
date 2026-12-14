package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CTCard extends JPanel {
    private final boolean hasHeader;
    private final JLabel headerLabel;
    private final JPanel contentPanel;

    public CTCard() {
        this(null);
    }

    public CTCard(String header) {
        setLayout(new BorderLayout());
        setBackground(CTColors.BG_CARD);
        setBorder(BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH));
        setOpaque(true);

        hasHeader = header != null && !header.isBlank();

        if (hasHeader) {
            headerLabel = new JLabel(header);
            headerLabel.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
            headerLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
            headerLabel.setBorder(new EmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4));
            add(headerLabel, BorderLayout.NORTH);

            JSeparator separator = new JSeparator();
            separator.setForeground(com.cybertrace.ui.theme.CTColors.BORDER_SUBTLE);
            add(separator, BorderLayout.NORTH);
        } else {
            headerLabel = null;
        }

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CTColors.BG_CARD);
        contentPanel.setBorder(new EmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        add(contentPanel, BorderLayout.CENTER);
    }

    public void addContent(Component comp) {
        contentPanel.add(comp);
    }

    public void setContentLayout(LayoutManager layout) {
        contentPanel.setLayout(layout);
    }

    public JPanel getContentPanel() { return contentPanel; }
}