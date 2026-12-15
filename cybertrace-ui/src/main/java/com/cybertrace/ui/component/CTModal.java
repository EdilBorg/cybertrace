package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class CTModal extends JDialog {
    private final JPanel container;
    private final JPanel body;
    private final JPanel footer;
    private final JLabel titleLabel;
    private final JButton closeButton;
    private final Component returnFocus;

    public CTModal(Frame owner, String title, boolean modal) {
        super(owner, title, modal);
        this.returnFocus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBackground(new Color(0, 0, 0, 0));

        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(CTColors.OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);
        setContentPane(overlay);

        container = new JPanel(new BorderLayout());
        container.setBackground(CTColors.BG_CARD);
        container.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JPanel header = new JPanel(new BorderLayout(CTSpacing.SPACE_2, 0));
        header.setBackground(CTColors.BG_CARD);
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4)
        ));
        titleLabel = new JLabel(title == null ? "" : title);
        titleLabel.setFont(CTTypography.headingLg());
        titleLabel.setForeground(CTColors.TEXT_PRIMARY);
        closeButton = new JButton(CTIcon.load("close", 16, CTColors.TEXT_SECONDARY));
        closeButton.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, CTSpacing.SPACE_2, CTSpacing.SPACE_2, CTSpacing.SPACE_2));
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setToolTipText("Fechar");
        closeButton.getAccessibleContext().setAccessibleName("Fechar");
        closeButton.addActionListener(e -> dispose());
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(closeButton, BorderLayout.EAST);

        body = new JPanel(new BorderLayout());
        body.setBackground(CTColors.BG_CARD);
        body.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        footer.setBackground(CTColors.BG_CARD);
        footer.setPreferredSize(new Dimension(0, 64));
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_3, CTSpacing.SPACE_4)
        ));

        container.add(header, BorderLayout.NORTH);
        container.add(body, BorderLayout.CENTER);
        container.add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        overlay.add(container, gbc);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeModal");
        getRootPane().getActionMap().put("closeModal", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dispose(); }
        });

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (returnFocus != null && returnFocus.isShowing()) {
                    returnFocus.requestFocusInWindow();
                }
            }
        });

        setSize(600, 480);
        setLocationRelativeTo(owner);
        setMinimumSize(new Dimension(420, 280));
    }

    public void setContent(Component content) {
        body.removeAll();
        JScrollPane scroll = new JScrollPane(new ScrollableContent(content));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CTColors.BG_CARD);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        body.add(scroll, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    private static final class ScrollableContent extends JPanel implements Scrollable {
        ScrollableContent(Component content) {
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

    public JPanel getBodyPanel() { return body; }
    public JPanel getFooterPanel() { return footer; }

    public void addFooterAction(JButton button) {
        footer.add(button);
        footer.revalidate();
        footer.repaint();
    }

    public void setDialogSize(int width, int height) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxW = Math.max(420, screen.width - 80);
        int maxH = Math.max(280, screen.height - 80);
        setSize(Math.min(width, maxW), Math.min(height, maxH));
        setLocationRelativeTo(getOwner());
    }

    public void setTitleText(String title) { titleLabel.setText(title == null ? "" : title); }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            int maxH = Math.max(280, screen.height - 80);
            if (getHeight() > maxH) setSize(getWidth(), maxH);
            setLocationRelativeTo(getOwner());
        }
        super.setVisible(visible);
        if (visible) closeButton.requestFocusInWindow();
    }
}
