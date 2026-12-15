package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CTCard extends JPanel {
    private final JPanel headerPanel;
    private final JLabel headerLabel;
    private final JLabel subtitleLabel;
    private final JPanel contentPanel;
    private final JPanel footerPanel;

    public CTCard() {
        this(null);
    }

    public CTCard(String header) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        boolean hasHeader = header != null && !header.isBlank();
        headerLabel = new JLabel(hasHeader ? header : "");
        headerLabel.setFont(CTTypography.headingMd());
        headerLabel.setForeground(CTColors.TEXT_PRIMARY);

        subtitleLabel = new JLabel();
        subtitleLabel.setFont(CTTypography.caption());
        subtitleLabel.setForeground(CTColors.TEXT_SECONDARY);
        subtitleLabel.setVisible(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(headerLabel);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(subtitleLabel);

        headerPanel = new JPanel(new BorderLayout(CTSpacing.SPACE_2, 0));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4));
        if (hasHeader) {
            headerPanel.add(titlePanel, BorderLayout.WEST);
        }

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(hasHeader ? 0 : CTSpacing.SPACE_4,
            CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(CTSpacing.BORDER_WIDTH, 0, 0, 0, CTColors.BORDER_ROW),
            new EmptyBorder(CTSpacing.SPACE_2, CTSpacing.SPACE_4, CTSpacing.SPACE_2, CTSpacing.SPACE_4)
        ));
        footerPanel.setVisible(false);

        if (hasHeader) {
            add(headerPanel, BorderLayout.NORTH);
        }
        add(contentPanel, BorderLayout.CENTER);
    }

    public void addContent(Component comp) {
        if (comp instanceof JComponent child) {
            child.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        contentPanel.add(comp);
    }

    public void addFooter(Component comp) {
        footerPanel.setVisible(true);
        if (comp instanceof JComponent jc) {
            jc.setAlignmentX(Component.RIGHT_ALIGNMENT);
        }
        footerPanel.add(comp, BorderLayout.EAST);
        if (footerPanel.getParent() == null) {
            add(footerPanel, BorderLayout.SOUTH);
        }
        revalidate();
    }

    public void setContentLayout(LayoutManager layout) {
        contentPanel.setLayout(layout);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle == null ? "" : subtitle);
        subtitleLabel.setVisible(subtitle != null && !subtitle.isBlank());
    }

    public void setHeaderAction(Component component) {
        headerPanel.add(component, BorderLayout.EAST);
    }

    public JLabel getHeaderLabel() { return headerLabel; }
    public JLabel getSubtitleLabel() { return subtitleLabel; }
    public JPanel getContentPanel() { return contentPanel; }
    public JPanel getHeaderPanel() { return headerPanel; }
    public JPanel getFooterPanel() { return footerPanel; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1,
            CTSpacing.RADIUS_MD, CTSpacing.RADIUS_MD);
        g2.setColor(CTColors.BG_CARD);
        g2.fill(shape);
        g2.setColor(CTColors.BORDER_SUBTLE);
        g2.setStroke(new BasicStroke(CTSpacing.BORDER_WIDTH));
        g2.draw(shape);
        g2.dispose();
    }
}
