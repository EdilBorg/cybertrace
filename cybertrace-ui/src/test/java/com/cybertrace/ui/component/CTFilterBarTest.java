package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTSpacing;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CTFilterBarTest {

    @Test
    void searchFiltersCountAndActions_shareCaptionAndControlRows() throws Exception {
        JPanel holder = new JPanel();
        CTFilterBar[] holderBar = new CTFilterBar[1];
        SwingUtilities.invokeAndWait(() -> {
            CTFilterBar bar = new CTFilterBar("Endpoint ou fornecedor");
            bar.addFilter("Fornecedor", "Todos", "VulnRadar", "Shodan", "Guardr");
            bar.addFilter("Estado", "Todos", "Sucesso", "Erro");
            bar.addFilter("Período", "24 horas", "7 dias", "30 dias", "Tudo");
            bar.addAction(new CTButton("Exportar", CTButton.Variant.SECONDARY));
            bar.setCount(12, "operação", "operações");
            holderBar[0] = bar;
            holder.add(bar);
            holder.setSize(1280, 160);
            layout(holder);
        });

        CTFilterBar bar = holderBar[0];
        List<JLabel> captions = List.of(
            bar.getSearchLabel(),
            bar.getFilterLabel("Fornecedor"),
            bar.getFilterLabel("Estado"),
            bar.getFilterLabel("Período")
        );
        int captionY = yIn(bar, captions.get(0));
        for (JLabel caption : captions) {
            assertEquals("Pesquisa", bar.getSearchLabel().getText());
            assertEquals(captionY, yIn(bar, caption), "captions must start on the same line");
        }

        JTextField search = bar.getSearchField().getTextField();
        JComboBox<?> provider = bar.getFilter("Fornecedor");
        JComboBox<?> status = bar.getFilter("Estado");
        JComboBox<?> period = bar.getFilter("Período");
        int controlY = yIn(bar, search);
        for (Component control : List.of(provider, status, period)) {
            assertEquals(controlY, yIn(bar, control), "controls must start on the same line");
            assertEquals(CTSpacing.INPUT_HEIGHT, control.getHeight(), "filter controls must share input height");
        }
        assertEquals(CTSpacing.INPUT_HEIGHT, search.getHeight(), "search must share input height");

        JButton export = findButton(bar.getActionsPanel(), "Exportar");
        assertNotNull(export);
        assertTrue(xIn(bar, bar.getCountLabel()) < xIn(bar, export), "count must sit before the actions");
        assertEquals(36, export.getHeight());
        assertEquals(yIn(bar, export) + export.getHeight(),
            yIn(bar, bar.getCountLabel()) + bar.getCountLabel().getHeight(),
            "count and export must share a bottom edge");
    }

    @Test
    void narrowWidth_stacksMetaBelowFieldsWithoutOverflow() throws Exception {
        CTFilterBar bar = layoutBar(788);

        assertTrue(yIn(bar, bar.getMetaPanel()) > yIn(bar, bar.getFieldsPanel()),
            "meta row must move below the fields when they do not fit side by side");
        assertAllWithinWidth(bar);
        assertEquals("12 operações", bar.getCountLabel().getText());
        assertNotNull(findButton(bar.getActionsPanel(), "Exportar"));
    }

    @Test
    void veryNarrowWidth_wrapsFieldsAndKeepsEveryControlInsideTheBar() throws Exception {
        CTFilterBar bar = layoutBar(560);

        assertTrue(yIn(bar, bar.getFilterLabel("Período")) > yIn(bar, bar.getFilterLabel("Fornecedor")),
            "the third filter must wrap to a new line");
        assertAllWithinWidth(bar);
        assertEquals(CTSpacing.INPUT_HEIGHT, bar.getSearchField().getTextField().getHeight());
        assertEquals(CTSpacing.INPUT_HEIGHT, bar.getFilter("Fornecedor").getHeight());
    }

    private static CTFilterBar layoutBar(int width) throws Exception {
        CTFilterBar[] holder = new CTFilterBar[1];
        SwingUtilities.invokeAndWait(() -> {
            CTFilterBar bar = new CTFilterBar("Endpoint ou fornecedor");
            bar.addFilter("Fornecedor", "Todos", "VulnRadar", "Shodan", "Guardr");
            bar.addFilter("Estado", "Todos", "Sucesso", "Erro");
            bar.addFilter("Período", "24 horas", "7 dias", "30 dias", "Tudo");
            bar.addAction(new CTButton("Exportar", CTButton.Variant.SECONDARY));
            bar.setCount(12, "operação", "operações");
            bar.setSize(width, 200);
            layout(bar);
            holder[0] = bar;
        });
        return holder[0];
    }

    private static void assertAllWithinWidth(CTFilterBar bar) {
        for (Component component : new Component[]{bar.getSearchField(), bar.getFilter("Fornecedor"),
            bar.getFilter("Estado"), bar.getFilter("Período"), bar.getCountLabel(),
            findButton(bar.getActionsPanel(), "Exportar")}) {
            assertNotNull(component);
            int right = rightIn(bar, component);
            assertTrue(right <= bar.getWidth(),
                component.getClass().getSimpleName() + " must not overflow the filter bar: " + right + " > " + bar.getWidth());
        }
    }

    private static JButton findButton(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton button && text.equals(button.getText())) return button;
            if (child instanceof Container container) {
                JButton found = findButton(container, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int xIn(Container root, Component component) {
        return SwingUtilities.convertPoint(component, 0, 0, root).x;
    }

    private static int yIn(Container root, Component component) {
        return SwingUtilities.convertPoint(component, 0, 0, root).y;
    }

    private static int rightIn(Container root, Component component) {
        Point point = SwingUtilities.convertPoint(component, component.getWidth(), 0, root);
        return point.x;
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) layout(nested);
        }
    }
}
