package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CTFilterBar extends JPanel {
    private final CTTextField searchField;
    private final JPanel filtersPanel;
    private final JPanel chipsPanel;
    private final JLabel countLabel;
    private final Map<String, JComboBox<String>> filters = new LinkedHashMap<>();

    public CTFilterBar(String searchPlaceholder) {
        setLayout(new MigLayout("insets 0, fillx, wrap 5", "[grow,240:280:360][][][][grow,right]", "[]8[]"));
        setOpaque(false);

        searchField = CTTextField.search(searchPlaceholder);
        searchField.getTextField().setPreferredSize(new Dimension(280, CTSpacing.INPUT_HEIGHT));
        add(searchField, "growx");

        filtersPanel = new JPanel(new MigLayout("insets 0, gap 8", "", "[]"));
        filtersPanel.setOpaque(false);
        add(filtersPanel, "growx");

        countLabel = new JLabel("");
        countLabel.setFont(CTTypography.caption());
        countLabel.setForeground(CTColors.TEXT_SECONDARY);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        add(countLabel, "right");

        chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        chipsPanel.setOpaque(false);
        add(chipsPanel, "span 5, growx, hidemode 3");
        chipsPanel.setVisible(false);
    }

    public CTTextField getSearchField() { return searchField; }
    public JComboBox<String> addFilter(String label, String... options) {
        JPanel group = new JPanel(new BorderLayout(0, 2));
        group.setOpaque(false);
        JLabel caption = new JLabel(label);
        caption.setFont(CTTypography.label());
        caption.setForeground(CTColors.TEXT_SECONDARY);
        caption.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        JComboBox<String> combo = new JComboBox<>(options);
        combo.setFont(CTTypography.body());
        combo.setBackground(CTColors.BG_CARD);
        combo.setForeground(CTColors.TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(140, CTSpacing.INPUT_HEIGHT));
        combo.getAccessibleContext().setAccessibleName(label);
        group.add(caption, BorderLayout.NORTH);
        group.add(combo, BorderLayout.CENTER);
        filtersPanel.add(group);
        filters.put(label, combo);
        return combo;
    }

    public JComboBox<String> getFilter(String label) { return filters.get(label); }
    public void setCount(int count, String singular, String plural) {
        if (count < 0) {
            countLabel.setText("");
        } else if (plural == null || plural.isBlank()) {
            countLabel.setText(count + " " + singular);
        } else {
            countLabel.setText(count + " " + (count == 1 ? singular : plural));
        }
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

        if (onClearAll != null && getComponent(0) != null && chipsPanel.getComponentCount() == 1) {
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
}
