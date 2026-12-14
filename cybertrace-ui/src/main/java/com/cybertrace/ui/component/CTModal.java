package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class CTModal extends JDialog {
    private final JPanel contentPanel;
    private final JPanel buttonPanel;
    private final Timer fadeTimer;
    private float opacity = 0f;
    private boolean fadingIn = true;

    public CTModal(Frame owner, String title, boolean modal) {
        super(owner, title, modal);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, (int) (0.7 * 255 * opacity)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        overlay.setOpaque(false);
        setContentPane(overlay);

        JPanel container = new JPanel();
        container.setLayout(new BorderLayout());
        container.setBackground(CTColors.BG_CARD);
        container.setBorder(BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, CTSpacing.BORDER_WIDTH));
        container.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));
        container.setPreferredSize(new Dimension(560, 400));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CTColors.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, CTSpacing.BORDER_WIDTH, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4)
        ));

        JLabel titleLabel = new JLabel(getTitle());
        titleLabel.setFont(CTTypography.headingLg());
        titleLabel.setForeground(CTColors.TEXT_PRIMARY);
        header.add(titleLabel, BorderLayout.WEST);

        JButton closeButton = new JButton("✕");
        closeButton.setFont(CTTypography.caption());
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setForeground(CTColors.TEXT_SECONDARY);
        closeButton.addActionListener(e -> dispose());
        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { closeButton.setForeground(CTColors.TEXT_PRIMARY); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { closeButton.setForeground(CTColors.TEXT_SECONDARY); }
        });
        header.add(new JLabel(), BorderLayout.CENTER); // spacer
        header.add(closeButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CTColors.BG_CARD);
        content.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        add(content, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        footer.setBackground(CTColors.BG_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(CTSpacing.BORDER_WIDTH, 0, 0, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4)
        ));
        add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        overlay.add(container, gbc);

        // Animations
        fadeTimer = new Timer(16, e -> {
            if (fadingIn) {
                opacity += 0.1f;
                if (opacity >= 1f) {
                    opacity = 1f;
                    ((Timer) e.getSource()).stop();
                }
            } else {
                opacity -= 0.1f;
                if (opacity <= 0f) {
                    opacity = 0f;
                    ((Timer) e.getSource()).stop();
                    setVisible(false);
                    dispose();
                }
            }
            getContentPane().repaint();
        });
        fadeTimer.setInitialDelay(0);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) {
                fadingIn = true;
                opacity = 0f;
                fadeTimer.start();
            }
        });

        setSize(600, 500);
        setLocationRelativeTo(getOwner());
    }

    public void setContent(Component content) {
        Container container = getContentPane().getComponent(0);
        if (container instanceof JPanel panel) {
            Component oldContent = panel.getComponent(1);
            if (oldContent instanceof JComponent) {
                panel.remove(oldContent);
                panel.add(content, BorderLayout.CENTER);
                panel.revalidate();
                panel.repaint();
            }
        }
    }

    public void addFooterAction(JButton button) {
        Container container = getContentPane().getComponent(0);
        if (container instanceof JPanel panel) {
            Component footer = panel.getComponent(2);
            if (footer instanceof JPanel footerPanel) {
                footerPanel.add(button);
                footerPanel.revalidate();
                footerPanel.repaint();
            }
        }
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            super.setVisible(true);
        } else {
            fadingIn = false;
            Timer fadeOut = new Timer(16, e -> {
                opacity -= 0.1f;
                if (opacity <= 0f) {
                    opacity = 0f;
                    ((Timer) e.getSource()).stop();
                    super.setVisible(false);
                    dispose();
                }
                getContentPane().repaint();
            });
            fadeOut.start();
        }
    }
}