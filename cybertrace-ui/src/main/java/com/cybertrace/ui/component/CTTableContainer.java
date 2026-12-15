package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;

import javax.swing.*;
import java.awt.*;

public class CTTableContainer extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JScrollPane scrollPane;
    private final CTTable table;
    private JComponent emptyState;
    private JComponent loadingState;
    private JComponent errorState;

    public CTTableContainer(CTTable table) {
        this.table = table;
        setLayout(cards);
        setOpaque(false);
        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CTColors.BG_CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, "table");
    }

    public CTTable getTable() { return table; }
    public JScrollPane getScrollPane() { return scrollPane; }

    public void setEmptyState(JComponent state) {
        emptyState = state;
        add(state, "empty");
    }

    public void setLoadingState(JComponent state) {
        loadingState = state;
        add(state, "loading");
    }

    public void setErrorState(JComponent state) {
        errorState = state;
        add(state, "error");
    }

    public void showTable() { cards.show(this, "table"); }
    public void showEmpty() { if (emptyState != null) cards.show(this, "empty"); }
    public void showLoading() { if (loadingState != null) cards.show(this, "loading"); }
    public void showError() { if (errorState != null) cards.show(this, "error"); }
}
