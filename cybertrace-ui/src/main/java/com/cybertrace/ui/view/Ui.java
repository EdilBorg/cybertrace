package com.cybertrace.ui.view;

import com.cybertrace.ui.component.CTIcon;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Ui {
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.getDefault())
        .withZone(ZoneId.systemDefault());

    private Ui() {}

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text == null ? "" : text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height));
        return label;
    }

    static JLabel muted(String text) {
        return label(text, CTTypography.bodySm(), CTColors.TEXT_SECONDARY);
    }

    static JPanel column() {
        return new ColumnPanel();
    }

    private static final class ColumnPanel extends JPanel {
        ColumnPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }

        @Override protected void addImpl(Component comp, Object constraints, int index) {
            if (comp instanceof JComponent child) child.setAlignmentX(Component.LEFT_ALIGNMENT);
            super.addImpl(comp, constraints, index);
        }
    }

    static JPanel row(int gap) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }

    static JScrollPane scroll(Component component) {
        JScrollPane scroll = new JScrollPane(new WidthTrackingPanel(component));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(Component content) {
            super(new BorderLayout());
            setOpaque(false);
            add(content, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    static JPanel transparentBorder(int top, int left, int bottom, int right) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        return panel;
    }

    static Icon icon(String name, int size) {
        return CTIcon.load(name, size, CTColors.TEXT_SECONDARY);
    }

    static String relative(long epochMillis) {
        if (epochMillis <= 0) return "—";
        long delta = System.currentTimeMillis() - epochMillis;
        if (delta < 60_000) return "agora";
        if (delta < 3_600_000) return (delta / 60_000) + " min atrás";
        if (delta < 86_400_000) return (delta / 3_600_000) + " h atrás";
        return DATE_TIME.format(Instant.ofEpochMilli(epochMillis));
    }

    static String bytes(long size) {
        if (size < 0) return "—";
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format(Locale.getDefault(), "%.1f KB", size / 1024.0);
        return String.format(Locale.getDefault(), "%.1f MB", size / (1024.0 * 1024.0));
    }

}
