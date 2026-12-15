package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class CTCodeViewer extends JPanel {
    private final JTextArea textArea;
    private final JLabel titleLabel;
    private final CTButton copyButton;
    private final CTBadge sanitizedBadge;

    public CTCodeViewer(String title) {
        setLayout(new BorderLayout(0, CTSpacing.SPACE_2));
        setOpaque(false);

        titleLabel = new JLabel(title);
        titleLabel.setFont(CTTypography.label());
        titleLabel.setForeground(CTColors.TEXT_SECONDARY);

        sanitizedBadge = CTBadge.neutral("Sanitizado");
        copyButton = new CTButton(CTIcon.load("copy", 14, CTColors.TEXT_SECONDARY), CTButton.Variant.GHOST);
        copyButton.setToolTipText("Copiar conteúdo");
        copyButton.getAccessibleContext().setAccessibleName("Copiar " + title);
        copyButton.addActionListener(e -> copy());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        header.setOpaque(false);
        header.add(titleLabel);
        header.add(sanitizedBadge);
        header.add(copyButton);
        add(header, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(CTTypography.mono());
        textArea.setBackground(CTColors.BG_INSET);
        textArea.setForeground(CTColors.TEXT_PRIMARY);
        textArea.setCaretColor(CTColors.ACCENT_RED);
        textArea.setSelectionColor(CTColors.BG_SURFACE);
        textArea.setSelectedTextColor(CTColors.TEXT_PRIMARY);
        textArea.setLineWrap(false);
        textArea.setWrapStyleWord(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3));
        textArea.getAccessibleContext().setAccessibleName(title);

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE));
        scroll.getViewport().setBackground(CTColors.BG_INSET);
        scroll.setPreferredSize(new Dimension(400, 220));
        add(scroll, BorderLayout.CENTER);
    }

    public void setContent(String content) {
        boolean empty = content == null || content.isBlank();
        textArea.setText(empty ? "Sem conteúdo disponível" : content);
        textArea.setForeground(empty ? CTColors.TEXT_SECONDARY : CTColors.TEXT_PRIMARY);
        copyButton.setEnabled(!empty);
    }

    public String getContent() { return textArea.getText(); }
    public JTextArea getTextArea() { return textArea; }
    public void setSanitized(boolean sanitized) { sanitizedBadge.setVisible(sanitized); }
    public void setTitle(String title) { titleLabel.setText(title); }

    private void copy() {
        if (textArea.getText().isBlank() || textArea.getText().equals("Sem conteúdo disponível")) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(textArea.getText()), null);
        CTToast.show(SwingUtilities.getWindowAncestor(this), "Copiado para a área de transferência", CTToast.Type.SUCCESS);
    }
}
