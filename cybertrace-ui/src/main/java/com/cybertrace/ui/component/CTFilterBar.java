package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CTFilterBar extends JPanel {
    private static final int SEARCH_MIN_WIDTH = 220;
    private static final int SEARCH_PREF_WIDTH = 300;
    private static final int SEARCH_MAX_WIDTH = 560;
    private static final int FILTER_WIDTH = 140;
    private static final int FIELD_GAP = CTSpacing.SPACE_2;
    private static final String SEARCH_CAPTION = "Pesquisa";

    private final CTTextField searchField;
    private final JLabel searchLabel;
    private final JPanel searchGroup;
    private final JPanel row = new JPanel();
    private final JPanel fields = new JPanel();
    private final JPanel meta = new JPanel(new BorderLayout(FIELD_GAP, 0));
    private final JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, FIELD_GAP, 0));
    private final JPanel chipsPanel;
    private final JLabel countLabel;
    private final List<JPanel> filterGroups = new ArrayList<>();
    private final Map<String, JLabel> filterLabels = new LinkedHashMap<>();
    private final Map<String, JComboBox<String>> filters = new LinkedHashMap<>();
    private LayoutMode mode;
    private boolean fieldsWrapped;

    private enum LayoutMode { WIDE, STACKED }

    public CTFilterBar(String searchPlaceholder) {
        setLayout(new MigLayout("insets 0, fillx, wrap 1", "[grow,fill]", "[]0[]"));
        setOpaque(false);

        searchLabel = caption(SEARCH_CAPTION);
        searchField = CTTextField.search(searchPlaceholder);
        searchField.getTextField().setPreferredSize(new Dimension(SEARCH_PREF_WIDTH, CTSpacing.INPUT_HEIGHT));
        searchField.getTextField().setMinimumSize(new Dimension(120, CTSpacing.INPUT_HEIGHT));
        searchGroup = fieldGroup(searchLabel, searchField);

        countLabel = new JLabel("");
        countLabel.setFont(CTTypography.caption());
        countLabel.setForeground(CTColors.TEXT_SECONDARY);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        countLabel.setVerticalAlignment(SwingConstants.CENTER);

        actionsPanel.setOpaque(false);
        meta.setOpaque(false);
        meta.add(countLabel, BorderLayout.WEST);
        meta.add(actionsPanel, BorderLayout.EAST);

        row.setOpaque(false);
        fields.setOpaque(false);
        add(row, "growx");

        chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        chipsPanel.setOpaque(false);
        add(chipsPanel, "growx, hidemode 3");
        chipsPanel.setVisible(false);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                updateLayoutForWidth(getWidth());
            }
        });
        applyLayout(LayoutMode.WIDE, false);
    }

    public CTTextField getSearchField() { return searchField; }

    public JComboBox<String> addFilter(String label, String... options) {
        JLabel groupLabel = caption(label);
        JComboBox<String> combo = new JComboBox<>(options);
        combo.setFont(CTTypography.body());
        combo.setBackground(CTColors.BG_CARD);
        combo.setForeground(CTColors.TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(FILTER_WIDTH, CTSpacing.INPUT_HEIGHT));
        combo.setMinimumSize(new Dimension(100, CTSpacing.INPUT_HEIGHT));
        combo.getAccessibleContext().setAccessibleName(label);

        JPanel group = fieldGroup(groupLabel, combo);
        filterGroups.add(group);
        filterLabels.put(label, groupLabel);
        filters.put(label, combo);
        applyLayout(mode, fieldsWrapped);
        updateLayoutForWidth(getWidth());
        return combo;
    }

    public JComboBox<String> getFilter(String label) { return filters.get(label); }
    public JLabel getSearchLabel() { return searchLabel; }
    public JLabel getFilterLabel(String label) { return filterLabels.get(label); }
    public JLabel getCountLabel() { return countLabel; }
    public JPanel getActionsPanel() { return actionsPanel; }
    JPanel getFieldsPanel() { return fields; }
    JPanel getMetaPanel() { return meta; }

    public void addAction(Component component) {
        if (component == null) return;
        actionsPanel.add(component);
        actionsPanel.setVisible(true);
        updateLayoutForWidth(getWidth());
        revalidate();
        repaint();
    }

    public void setCount(int count, String singular, String plural) {
        if (count < 0) {
            countLabel.setText("");
        } else if (plural == null || plural.isBlank()) {
            countLabel.setText(count + " " + singular);
        } else {
            countLabel.setText(count + " " + (count == 1 ? singular : plural));
        }
        updateLayoutForWidth(getWidth());
    }

    public void clearChips() {
        chipsPanel.removeAll();
        chipsPanel.setVisible(false);
        revalidate();
        repaint();
    }

    public void addChip(String text, Runnable onRemove, Runnable onClearAll) {
        chipsPanel.setVisible(true);
        JPanel chip = new JPanel(new BorderLayout(CTSpacing.SPACE_1, 0));
        chip.setBackground(CTColors.BG_SURFACE);
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(2, CTSpacing.SPACE_2, 2, CTSpacing.SPACE_1)
        ));
        JLabel label = new JLabel(text);
        label.setFont(CTTypography.caption());
        label.setForeground(CTColors.TEXT_SECONDARY);
        JButton remove = new JButton(CTIcon.load("close", 12, CTColors.TEXT_SECONDARY));
        remove.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        remove.setContentAreaFilled(false);
        remove.setFocusPainted(false);
        remove.setToolTipText("Remover filtro");
        remove.getAccessibleContext().setAccessibleName("Remover filtro " + text);
        remove.addActionListener(e -> {
            onRemove.run();
            chipsPanel.remove(chip);
            if (chipsPanel.getComponentCount() == 0) chipsPanel.setVisible(false);
            revalidate();
            repaint();
        });
        chip.add(label, BorderLayout.CENTER);
        chip.add(remove, BorderLayout.EAST);
        chipsPanel.add(chip);

        if (onClearAll != null && chipsPanel.getComponentCount() == 1) {
            JButton clear = new JButton("Limpar filtros");
            clear.setFont(CTTypography.caption());
            clear.setForeground(CTColors.TEXT_SECONDARY);
            clear.setContentAreaFilled(false);
            clear.setFocusPainted(false);
            clear.addActionListener(e -> {
                onClearAll.run();
                clearChips();
            });
            chipsPanel.add(clear);
        }
        revalidate();
        repaint();
    }

    @Override
    public void doLayout() {
        updateLayoutForWidth(getWidth());
        super.doLayout();
    }

    private void updateLayoutForWidth(int width) {
        if (width <= 0) return;
        int fieldsNeed = requiredFieldsWidth();
        boolean wrapFields = width < fieldsNeed;
        int metaWidth = meta.getPreferredSize().width;
        LayoutMode nextMode = width >= fieldsNeed + FIELD_GAP + metaWidth ? LayoutMode.WIDE : LayoutMode.STACKED;
        if (nextMode != mode || wrapFields != fieldsWrapped) {
            applyLayout(nextMode, wrapFields);
        }
    }

    private int requiredFieldsWidth() {
        int count = 1 + filterGroups.size();
        return SEARCH_MIN_WIDTH + filterGroups.size() * FILTER_WIDTH + Math.max(0, count - 1) * FIELD_GAP;
    }

    private void applyLayout(LayoutMode newMode, boolean wrapFields) {
        mode = newMode;
        fieldsWrapped = wrapFields;

        fields.removeAll();
        if (wrapFields) {
            fields.setLayout(new MigLayout("insets 0, fillx, wrap 2, gap 8", "[grow,fill][grow,fill]", "[]8[]"));
            fields.add(searchGroup, "span 2, growx, aligny top");
            for (JPanel group : filterGroups) {
                fields.add(group, "growx, aligny top, w 140!");
            }
        } else {
            String columns = "[grow,fill]" + "[140!]".repeat(filterGroups.size());
            fields.setLayout(new MigLayout("insets 0, fillx, gap 8", columns, "[]"));
            fields.add(searchGroup, "growx, aligny top, w " + SEARCH_MIN_WIDTH + ":" + SEARCH_PREF_WIDTH + ":" + SEARCH_MAX_WIDTH);
            for (JPanel group : filterGroups) {
                fields.add(group, "growx, aligny top");
            }
        }

        row.removeAll();
        if (newMode == LayoutMode.WIDE) {
            row.setLayout(new MigLayout("insets 0, fillx, gap 8", "[grow,fill][pref!]", "[]"));
            row.add(fields, "growx");
            row.add(meta, "aligny bottom");
        } else {
            row.setLayout(new MigLayout("insets 0, fillx, wrap 1, gap 8", "[grow,fill]", "[]8[]"));
            row.add(fields, "growx");
            row.add(meta, "growx");
        }
        row.revalidate();
        revalidate();
        repaint();
    }

    private static JPanel fieldGroup(JLabel label, JComponent field) {
        JPanel group = new JPanel(new MigLayout("insets 0, fillx, wrap 1, gap 0",
            "[grow,fill]", "[]2[" + CTSpacing.INPUT_HEIGHT + "!]"));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setAlignmentY(Component.TOP_ALIGNMENT);
        JPanel fieldHolder = new JPanel(new BorderLayout());
        fieldHolder.setOpaque(false);
        fieldHolder.add(field, BorderLayout.CENTER);
        group.add(label, "growx");
        group.add(fieldHolder, "growx, h " + CTSpacing.INPUT_HEIGHT + "!");
        return group;
    }

    private static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(CTTypography.label());
        label.setForeground(CTColors.TEXT_SECONDARY);
        return label;
    }
}
