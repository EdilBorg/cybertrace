package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;

public class CTLoadingState extends JPanel {
    private final Timer timer;
    private int offset;
    private final int rows;

    public CTLoadingState() {
        this(4);
    }

    public CTLoadingState(int rows) {
        this.rows = Math.max(1, Math.min(rows, 6));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        JLabel caption = new JLabel("A carregar...");
        caption.setFont(CTTypography.caption());
        caption.setForeground(CTColors.TEXT_SECONDARY);
        caption.setBorder(BorderFactory.createEmptyBorder(0, 0, CTSpacing.SPACE_3, 0));
        add(caption);

        timer = new Timer(45, e -> {
            offset = (offset + 2) % 100;
            repaint();
        });
        timer.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    public void stop() { timer.stop(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int y = CTSpacing.SPACE_8;
        int height = 28;
        for (int i = 0; i < rows; i++) {
            int width = getWidth() - CTSpacing.SPACE_8 - (i % 3) * 30;
            Shape block = new java.awt.geom.RoundRectangle2D.Float(CTSpacing.SPACE_4, y,
                Math.max(60, width), height, CTSpacing.RADIUS_SM, CTSpacing.RADIUS_SM);
            g2.setColor(CTColors.BG_SURFACE);
            g2.fill(block);
            g2.setColor(CTColors.BG_HOVER);
            int shimmerWidth = Math.max(30, getWidth() / 5);
            int shimmerX = CTSpacing.SPACE_4 + (offset * Math.max(1, getWidth()) / 100) - shimmerWidth / 2;
            g2.setClip(block);
            g2.fillRect(shimmerX, y, shimmerWidth, height);
            g2.setClip(null);
            y += height + CTSpacing.SPACE_2;
        }
        g2.dispose();
    }
}
