package com.cybertrace.ui.component;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class CTCardTest {

    @Test
    void contentPanel_hasVerticalBoxLayoutByDefault() {
        CTCard card = new CTCard("Titulo");

        assertTrue(card.getLayout() instanceof BorderLayout);
        assertTrue(card.getContentPanel().getLayout() instanceof BoxLayout);
        BoxLayout layout = (BoxLayout) card.getContentPanel().getLayout();
        assertEquals(BoxLayout.Y_AXIS, layout.getAxis());
    }

    @Test
    void addContent_addsComponentToContentPanel() {
        CTCard card = new CTCard();
        JLabel content = new JLabel("conteudo");

        card.addContent(content);

        assertSame(card.getContentPanel(), content.getParent());
        assertEquals(1, card.getContentPanel().getComponentCount());
        assertEquals(1, card.getComponentCount());
    }

    @Test
    void setContentLayout_changesOnlyContentPanelLayout() {
        CTCard card = new CTCard("Titulo");
        BorderLayout newLayout = new BorderLayout();

        card.setContentLayout(newLayout);

        assertSame(newLayout, card.getContentPanel().getLayout());
        assertTrue(card.getLayout() instanceof BorderLayout);
        assertNotSame(newLayout, card.getLayout());
    }
}
