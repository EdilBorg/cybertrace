package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CTSidebar extends JPanel {
    private final List<SidebarItem> items = new ArrayList<>();
    private final JList<SidebarItem> list;
    private final DefaultListModel<SidebarItem> listModel;
    private final Consumer<String> onNavigate;
    private boolean collapsed = false;
    private int expandedWidth = 240;
    private int collapsedWidth = 64;

    public CTSidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setLayout(new BorderLayout());
        setBackground(CTColors.BG_SIDEBAR);
        setPreferredSize(new Dimension(expandedWidth, 0));
        setMinimumSize(new Dimension(collapsedWidth, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, CTSpacing.BORDER_WIDTH, CTColors.BORDER_SUBTLE));

        listModel = new DefaultListModel<>();
        list = new JList<>(listModel);
        list.setBackground(CTColors.BG_SIDEBAR);
        list.setForeground(CTColors.TEXT_PRIMARY);
        list.setFont(CTTypography.body());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new SidebarCellRenderer());
        list.setFixedCellHeight(CTSpacing.SIDEBAR_ITEM_HEIGHT);
        list.setBorder(null);
        list.setFocusable(false);
        list.setOpaque(true);

        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0) {
                    SidebarItem item = listModel.get(index);
                    list.setSelectedIndex(index);
                    if (onNavigate != null) {
                        onNavigate.accept(item.id());
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CTColors.BG_SIDEBAR);
        scrollPane.getViewport().setBackground(CTColors.BG_SIDEBAR);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void addItem(String id, String text, Icon icon) {
        SidebarItem item = new SidebarItem(id, text, icon);
        items.add(item);
        listModel.addElement(item);
    }

    public void setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;
        setPreferredSize(new Dimension(collapsed ? collapsedWidth : expandedWidth, 0));
        revalidate();
        repaint();
    }

    public boolean isCollapsed() { return collapsed; }

    public void selectItem(String id) {
        for (int i = 0; i < listModel.getSize(); i++) {
            if (listModel.get(i).id().equals(id)) {
                list.setSelectedIndex(i);
                list.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    private static class SidebarItem {
        private final String id;
        private final String text;
        private final Icon icon;

        SidebarItem(String id, String text, Icon icon) {
            this.id = id;
            this.text = text;
            this.icon = icon;
        }

        public String id() { return id; }
        public String text() { return text; }
        public Icon icon() { return icon; }
    }

    private class SidebarCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            SidebarItem item = (SidebarItem) value;

            setOpaque(true);
            setFont(CTTypography.body());
            setBorder(BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3));

            if (isSelected) {
                setBackground(CTColors.BG_SURFACE);
                setForeground(CTColors.TEXT_PRIMARY);
                // Left accent bar will be painted by the list itself via custom painting
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, CTColors.ACCENT_RED),
                    BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3 - 3, 0, CTSpacing.SPACE_3)
                ));
            } else {
                setBackground(CTColors.BG_SIDEBAR);
                setForeground(CTColors.TEXT_SECONDARY);
                setBorder(BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3));
            }

            if (item.icon != null) {
                setIcon(item.icon);
                setIconTextGap(CTSpacing.SPACE_2);
            } else {
                setIcon(null);
            }

            setText(item.text);
            setHorizontalAlignment(SwingConstants.LEFT);

            return label;
        }
    }
}