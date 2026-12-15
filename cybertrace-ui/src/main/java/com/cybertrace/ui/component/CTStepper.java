package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CTStepper extends JPanel {
    private final List<String> steps;
    private final List<JLabel> labels = new ArrayList<>();
    private final JLabel compactLabel;
    private int currentStep;

    public CTStepper(String... steps) {
        this.steps = List.of(steps);
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));

        JPanel row = new JPanel(new GridLayout(1, this.steps.size(), CTSpacing.SPACE_2, 0));
        row.setOpaque(false);
        for (int i = 0; i < this.steps.size(); i++) {
            JLabel label = new JLabel();
            label.setFont(CTTypography.label());
            label.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));
            labels.add(label);
            row.add(label);
        }
        compactLabel = new JLabel();
        compactLabel.setFont(CTTypography.label());
        compactLabel.setForeground(CTColors.TEXT_SECONDARY);
        add(row, BorderLayout.CENTER);
        setCurrentStep(0);
    }

    public void setCurrentStep(int step) {
        currentStep = Math.max(0, Math.min(step, steps.size() - 1));
        for (int i = 0; i < labels.size(); i++) {
            JLabel label = labels.get(i);
            String title = steps.get(i);
            if (i < currentStep) {
                label.setText((i + 1) + "  " + title);
                label.setIcon(CTIcon.load("check-circle", 14, CTColors.STATUS_SUCCESS));
                label.setForeground(CTColors.TEXT_SECONDARY);
            } else if (i == currentStep) {
                label.setText((i + 1) + "  " + title);
                label.setIcon(null);
                label.setForeground(CTColors.TEXT_PRIMARY);
            } else {
                label.setText((i + 1) + "  " + title);
                label.setIcon(null);
                label.setForeground(CTColors.TEXT_MUTED);
            }
            label.setIconTextGap(CTSpacing.SPACE_1);
        }
        compactLabel.setText("Passo " + (currentStep + 1) + " de " + steps.size() + " — " + steps.get(currentStep));
        revalidate();
        repaint();
    }

    public int getCurrentStep() { return currentStep; }

    @Override
    public void doLayout() {
        super.doLayout();
        if (getWidth() < 560 && getComponentCount() > 0) {
            Component c = getComponent(0);
            if (c != compactLabel) {
                removeAll();
                add(compactLabel, BorderLayout.CENTER);
                revalidate();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (labels.isEmpty() || getWidth() < 560) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(CTColors.BORDER_SUBTLE);
        int y = getHeight() - 1;
        g2.fillRect(0, y, getWidth(), 1);
        int segment = getWidth() / labels.size();
        g2.setColor(CTColors.ACCENT_RED);
        g2.fillRect(0, y, Math.min(getWidth(), segment * (currentStep + 1)), 2);
        g2.dispose();
    }
}
