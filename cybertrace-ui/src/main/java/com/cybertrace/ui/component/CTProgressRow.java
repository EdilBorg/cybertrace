package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;

public class CTProgressRow extends JPanel {
    private final JLabel providerLabel;
    private final JLabel statusLabel;
    private final JLabel detailLabel;
    private final JProgressBar progressBar;

    public CTProgressRow(String provider) {
        setLayout(new BorderLayout(CTSpacing.SPACE_2, CTSpacing.SPACE_1));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));

        providerLabel = new JLabel(provider);
        providerLabel.setFont(CTTypography.headingSm());
        providerLabel.setForeground(CTColors.TEXT_PRIMARY);

        statusLabel = new JLabel("Não configurado");
        statusLabel.setFont(CTTypography.caption());
        statusLabel.setForeground(CTColors.TEXT_SECONDARY);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(providerLabel, BorderLayout.WEST);
        top.add(statusLabel, BorderLayout.EAST);

        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(0, 5));
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);
        progressBar.setVisible(false);

        detailLabel = new JLabel(" ");
        detailLabel.setFont(CTTypography.caption());
        detailLabel.setForeground(CTColors.TEXT_SECONDARY);

        JPanel middle = new JPanel(new BorderLayout(0, CTSpacing.SPACE_1));
        middle.setOpaque(false);
        middle.add(progressBar, BorderLayout.NORTH);
        middle.add(detailLabel, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
    }

    public void setStatus(String status, CTBadge.Variant variant) {
        statusLabel.setText(status);
        statusLabel.setForeground(variant.foreground());
    }

    public String getStatusText() {
        return statusLabel.getText();
    }

    public void setDetail(String detail) { detailLabel.setText(detail == null ? " " : detail); }
    public void setProgress(Integer percent) {
        if (percent == null) {
            progressBar.setVisible(true);
            progressBar.setIndeterminate(true);
        } else {
            progressBar.setVisible(true);
            progressBar.setIndeterminate(false);
            progressBar.setValue(Math.max(0, Math.min(100, percent)));
        }
    }
    public void hideProgress() { progressBar.setVisible(false); }
}
