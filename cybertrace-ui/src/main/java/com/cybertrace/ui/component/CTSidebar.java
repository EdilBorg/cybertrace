package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CTSidebar extends JPanel {
    private final List<SidebarItem> items = new ArrayList<>();
    private final JPanel itemsPanel;
    private final JPanel brandPanel;
    private final JLabel brandName;
    private final JLabel brandCaption;
    private final JLabel monogram;
    private final JButton collapseButton;
    private final JLabel footerLabel;
    private final Consumer<String> onNavigate;
    private boolean collapsed;
    private String selectedId;
    private int expandedWidth = CTSpacing.SIDEBAR_WIDTH;
    private final int collapsedWidth = CTSpacing.SIDEBAR_COLLAPSED_WIDTH;

    public CTSidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setLayout(new BorderLayout());
        setBackground(CTColors.BG_SIDEBAR);
        setPreferredSize(new Dimension(expandedWidth, 0));
        setMinimumSize(new Dimension(collapsedWidth, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, CTColors.BORDER_SUBTLE));
        setFocusable(true);

        brandPanel = new JPanel(new BorderLayout(CTSpacing.SPACE_2, 0));
        brandPanel.setOpaque(false);
        brandPanel.setPreferredSize(new Dimension(0, 56));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_4, 0, CTSpacing.SPACE_2));

        monogram = new JLabel("CT", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CTColors.ACCENT_RED);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 5, 5));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        monogram.setOpaque(false);
        monogram.setForeground(CTColors.BG_PRIMARY);
        monogram.setFont(CTTypography.headingSm());
        monogram.setPreferredSize(new Dimension(28, 28));

        brandName = new JLabel("CyberTrace");
        brandName.setFont(CTTypography.headingMd());
        brandName.setForeground(CTColors.TEXT_PRIMARY);
        brandCaption = new JLabel("Análise passiva");
        brandCaption.setFont(CTTypography.caption());
        brandCaption.setForeground(CTColors.TEXT_SECONDARY);

        brandName.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(brandName);
        brandText.add(brandCaption);

        JPanel brandLeft = new JPanel(new GridBagLayout());
        brandLeft.setOpaque(false);
        GridBagConstraints brandGbc = new GridBagConstraints();
        brandGbc.gridy = 0;
        brandGbc.anchor = GridBagConstraints.CENTER;
        brandGbc.insets = new Insets(0, 0, 0, CTSpacing.SPACE_2);
        brandLeft.add(monogram, brandGbc);
        brandGbc.gridx = 1;
        brandGbc.insets = new Insets(0, 0, 0, 0);
        brandGbc.anchor = GridBagConstraints.WEST;
        brandLeft.add(brandText, brandGbc);

        collapseButton = new JButton(CTIcon.load("collapse", 14, CTColors.TEXT_SECONDARY));
        collapseButton.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        collapseButton.setContentAreaFilled(false);
        collapseButton.setFocusPainted(false);
        collapseButton.setToolTipText("Colapsar navegação");
        collapseButton.getAccessibleContext().setAccessibleName("Colapsar navegação");
        collapseButton.addActionListener(e -> setCollapsed(!collapsed));

        brandPanel.add(brandLeft, BorderLayout.WEST);
        brandPanel.add(collapseButton, BorderLayout.EAST);
        add(brandPanel, BorderLayout.NORTH);

        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, CTSpacing.SPACE_2, CTSpacing.SPACE_2, CTSpacing.SPACE_2));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(CTColors.BG_SIDEBAR);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        footerLabel = new JLabel("Local · sem telemetria");
        footerLabel.setFont(CTTypography.caption());
        footerLabel.setForeground(CTColors.TEXT_SECONDARY);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_2));
        add(footerLabel, BorderLayout.SOUTH);
    }

    public void addItem(String id, String text, Icon icon) {
        items.add(new SidebarItem(id, null, text, icon));
        rebuild();
    }

    public void addGroup(String title) {
        items.add(new SidebarItem(null, title, null, null));
        rebuild();
    }

    public void setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;
        setPreferredSize(new Dimension(collapsed ? collapsedWidth : expandedWidth, 0));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0,
            collapsed ? CTSpacing.SPACE_1 + 2 : CTSpacing.SPACE_4, 0,
            collapsed ? CTSpacing.SPACE_1 : CTSpacing.SPACE_2));
        brandName.setVisible(!collapsed);
        brandCaption.setVisible(!collapsed);
        footerLabel.setVisible(!collapsed);
        collapseButton.setIcon(CTIcon.load(collapsed ? "expand" : "collapse", 14, CTColors.TEXT_SECONDARY));
        collapseButton.setToolTipText(collapsed ? "Expandir navegação" : "Colapsar navegação");
        collapseButton.getAccessibleContext().setAccessibleName(collapseButton.getToolTipText());
        rebuild();
        revalidate();
        repaint();
    }

    public boolean isCollapsed() { return collapsed; }

    public void selectItem(String id) {
        selectedId = id;
        for (Component component : itemsPanel.getComponents()) {
            if (component instanceof NavButton button) {
                button.setSelected(button.item.id.equals(id));
            }
        }
        repaint();
    }

    public String getSelectedItem() { return selectedId; }

    private void rebuild() {
        itemsPanel.removeAll();
        for (SidebarItem item : items) {
            if (item.groupTitle != null) {
                if (!collapsed) {
                    JLabel group = new JLabel(item.groupTitle.toUpperCase());
                    group.setFont(CTTypography.label());
                    group.setForeground(CTColors.TEXT_SECONDARY);
                    group.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_2, CTSpacing.SPACE_1, CTSpacing.SPACE_2));
                    group.setAlignmentX(Component.LEFT_ALIGNMENT);
                    itemsPanel.add(group);
                }
            } else {
                NavButton button = new NavButton(item);
                button.setAlignmentX(Component.LEFT_ALIGNMENT);
                itemsPanel.add(button);
                itemsPanel.add(Box.createVerticalStrut(2));
            }
        }
        itemsPanel.add(Box.createVerticalGlue());
        itemsPanel.revalidate();
        itemsPanel.repaint();
        selectItem(selectedId);
    }

    private record SidebarItem(String id, String groupTitle, String text, Icon icon) {}

    private class NavButton extends JButton {
        private final SidebarItem item;
        private boolean hover;
        private boolean keyboardFocus;

        NavButton(SidebarItem item) {
            super(item.text, item.icon);
            this.item = item;
            setFont(CTTypography.body());
            setForeground(CTColors.TEXT_SECONDARY);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(CTSpacing.SPACE_2);
            setFocusable(true);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new javax.swing.border.EmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_2));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, CTSpacing.SIDEBAR_ITEM_HEIGHT));
            setPreferredSize(new Dimension(collapsed ? 48 : expandedWidth - 16, CTSpacing.SIDEBAR_ITEM_HEIGHT));
            setToolTipText(collapsed ? item.text : null);
            getAccessibleContext().setAccessibleName(item.text);
            addActionListener(e -> {
                if (onNavigate != null) onNavigate.accept(item.id);
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { keyboardFocus = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { keyboardFocus = false; repaint(); }
            });
            if (collapsed) {
                setText("");
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new javax.swing.border.EmptyBorder(0, 0, 0, 0));
            }
        }

        @Override
        public void setSelected(boolean selected) {
            super.setSelected(selected);
            setForeground(selected ? CTColors.TEXT_PRIMARY : CTColors.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(CTColors.BG_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                g2.setColor(CTColors.ACCENT_RED);
                g2.fillRect(0, 4, 3, getHeight() - 8);
            } else if (hover) {
                g2.setColor(CTColors.BG_NAV_HOVER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
            }
            if (keyboardFocus && isFocusOwner() && !isSelected()) {
                g2.setColor(CTColors.TEXT_MUTED);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 6, 6));
            }
            g2.dispose();
            setForeground(isSelected() ? CTColors.TEXT_PRIMARY : CTColors.TEXT_SECONDARY);
            super.paintComponent(g);
        }
    }
}
