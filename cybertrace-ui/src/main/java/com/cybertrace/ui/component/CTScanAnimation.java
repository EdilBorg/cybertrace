package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

public class CTScanAnimation extends JPanel {
    private static final int ANIMATION_SIZE = 120;
    private static final int RING_WIDTH = 6;
    private static final int DELAY = 30;
    
    private float sweepAngle = 0f;
    private float rotationAngle = 0f;
    private float pulseScale = 1.0f;
    private boolean pulseGrowing = true;
    private boolean running = false;
    private Timer timer;

    public CTScanAnimation() {
        setOpaque(false);
        setPreferredSize(new Dimension(ANIMATION_SIZE, ANIMATION_SIZE));
        setMinimumSize(new Dimension(ANIMATION_SIZE, ANIMATION_SIZE));
        setMaximumSize(new Dimension(ANIMATION_SIZE, ANIMATION_SIZE));
        
        timer = new Timer(DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (running) {
                    // Sweep animation (radar sweep)
                    sweepAngle += 8f;
                    if (sweepAngle >= 360f) sweepAngle = 0f;
                    
                    // Rotation animation (outer ring)
                    rotationAngle += 2f;
                    if (rotationAngle >= 360f) rotationAngle = 0f;
                    
                    // Pulse animation (center dot)
                    if (pulseGrowing) {
                        pulseScale += 0.02f;
                        if (pulseScale >= 1.3f) pulseGrowing = false;
                    } else {
                        pulseScale -= 0.02f;
                        if (pulseScale <= 0.8f) pulseGrowing = true;
                    }
                    
                    repaint();
                }
            }
        });
    }

    public void start() {
        if (!running) {
            running = true;
            sweepAngle = 0f;
            rotationAngle = 0f;
            pulseScale = 1.0f;
            pulseGrowing = true;
            timer.start();
        }
    }

    public void stop() {
        running = false;
        timer.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int radius = Math.min(getWidth(), getHeight()) / 2 - 10;
        
        // Draw outer rotating ring (subtle)
        drawRotatingRing(g2d, centerX, centerY, radius);
        
        // Draw main scanning arc (radar sweep)
        drawRadarSweep(g2d, centerX, centerY, radius);
        
        // Draw center pulsing dot
        drawCenterPulse(g2d, centerX, centerY);
        
        // Draw inner static ring
        drawInnerRing(g2d, centerX, centerY, radius);
        
        g2d.dispose();
    }
    
    private void drawRotatingRing(Graphics2D g2d, int cx, int cy, int radius) {
        g2d.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.setColor(new Color(CTColors.ACCENT_RED.getRed(), CTColors.ACCENT_RED.getGreen(), CTColors.ACCENT_RED.getBlue(), 40));
        
        // Draw 4 rotating arcs
        for (int i = 0; i < 4; i++) {
            float start = rotationAngle + i * 90f;
            Arc2D.Float arc = new Arc2D.Float(
                cx - radius, cy - radius, radius * 2, radius * 2,
                start, 45f, Arc2D.OPEN
            );
            g2d.draw(arc);
        }
    }
    
    private void drawRadarSweep(Graphics2D g2d, int cx, int cy, int radius) {
        // Radar sweep with gradient-like effect
        for (int i = 0; i < 3; i++) {
            float alpha = 0.6f - i * 0.15f;
            float sweepWidth = 60f - i * 15f;
            
            Color color = new Color(
                CTColors.ACCENT_RED.getRed(),
                CTColors.ACCENT_RED.getGreen(),
                CTColors.ACCENT_RED.getBlue(),
                (int) (alpha * 255)
            );
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(3f - i * 0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            Arc2D.Float arc = new Arc2D.Float(
                cx - radius, cy - radius, radius * 2, radius * 2,
                sweepAngle - sweepWidth / 2, sweepWidth, Arc2D.OPEN
            );
            g2d.draw(arc);
        }
    }
    
    private void drawCenterPulse(Graphics2D g2d, int cx, int cy) {
        int pulseRadius = (int) (8 * pulseScale);
        g2d.setColor(new Color(
            CTColors.ACCENT_RED.getRed(),
            CTColors.ACCENT_RED.getGreen(),
            CTColors.ACCENT_RED.getBlue(),
            200
        ));
        g2d.fill(new Ellipse2D.Float(cx - pulseRadius, cy - pulseRadius, pulseRadius * 2, pulseRadius * 2));
        
        // Inner bright dot
        g2d.setColor(new Color(
            CTColors.ACCENT_RED.getRed(),
            CTColors.ACCENT_RED.getGreen(),
            CTColors.ACCENT_RED.getBlue(),
            255
        ));
        g2d.fill(new Ellipse2D.Float(cx - 3, cy - 3, 6, 6));
    }
    
    private void drawInnerRing(Graphics2D g2d, int cx, int cy, int radius) {
        g2d.setStroke(new BasicStroke(1f));
        g2d.setColor(new Color(CTColors.ACCENT_RED.getRed(), CTColors.ACCENT_RED.getGreen(), CTColors.ACCENT_RED.getBlue(), 30));
        g2d.draw(new Ellipse2D.Float(cx - radius + 20, cy - radius + 20, (radius - 20) * 2, (radius - 20) * 2));
    }
}
