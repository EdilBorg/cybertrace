package com.cybertrace.ui.view;

import com.cybertrace.ui.component.CTFilterBar;
import com.cybertrace.ui.theme.CTSpacing;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilterBarConsumersTest {

    @Test
    void filterBarsInTableViews_keepCaptionsAndControlsAlignedAtMinimumWidth() throws Exception {
        List<JPanel> views = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> {
            views.add(new SitesView());
            views.add(new VulnerabilitiesView());
            views.add(new HistoryView());
            views.add(new ReportsView());
        });

        for (JPanel view : views) {
            SwingUtilities.invokeAndWait(() -> {
                view.setSize(836, 600);
                layout(view);
            });
            CTFilterBar bar = findComponent(view, CTFilterBar.class);
            assertNotNull(bar, view.getClass().getSimpleName() + " must expose a filter bar");
            assertEquals("Pesquisa", bar.getSearchLabel().getText());

            int captionY = yIn(bar, bar.getSearchLabel());
            for (JLabel filterLabel : filterLabels(bar)) {
                assertEquals(captionY, yIn(bar, filterLabel),
                    view.getClass().getSimpleName() + " caption lines must align");
            }
            assertEquals(CTSpacing.INPUT_HEIGHT, bar.getSearchField().getTextField().getHeight());
            for (Component control : filterControls(bar)) {
                assertEquals(CTSpacing.INPUT_HEIGHT, control.getHeight(),
                    view.getClass().getSimpleName() + " controls must share input height");
            }
        }
    }

    @Test
    void history_exposesOneCountAndAWorkingExportAction() throws Exception {
        HistoryView[] holder = new HistoryView[1];
        SwingUtilities.invokeAndWait(() -> {
            HistoryView view = new HistoryView();
            view.setSize(1024, 768);
            layout(view);
            holder[0] = view;
        });

        HistoryView view = holder[0];
        CTFilterBar bar = findComponent(view, CTFilterBar.class);
        assertNotNull(bar);

        List<JLabel> operationCounts = new ArrayList<>();
        collectLabels(view, operationCounts);
        operationCounts.removeIf(label -> label.getText() == null || !label.getText().matches("\\d+ operaç(ão|ões)"));
        assertEquals(1, operationCounts.size(), "History must show the result count exactly once");
        assertEquals("0 operações", operationCounts.get(0).getText());

        JButton export = findButton(bar, "Exportar");
        assertNotNull(export);
        assertTrue(export.getActionListeners().length > 0, "Export action must remain connected");
        assertTrue(xIn(bar, bar.getCountLabel()) < xIn(bar, export), "export action must sit to the right of the count");
    }

    private static List<JLabel> filterLabels(CTFilterBar bar) {
        List<JLabel> labels = new ArrayList<>();
        for (String caption : List.of("Fornecedor", "Estado", "Período", "Autorização", "Tipo", "Severidade",
            "Confiança", "Formato")) {
            JLabel label = bar.getFilterLabel(caption);
            if (label != null) labels.add(label);
        }
        return labels;
    }

    private static List<Component> filterControls(CTFilterBar bar) {
        List<Component> controls = new ArrayList<>();
        for (String caption : List.of("Fornecedor", "Estado", "Período", "Autorização", "Tipo", "Severidade",
            "Confiança", "Formato")) {
            JComboBox<?> combo = bar.getFilter(caption);
            if (combo != null) controls.add(combo);
        }
        return controls;
    }

    private static void collectLabels(Container root, List<JLabel> labels) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label) labels.add(label);
            if (child instanceof Container container) collectLabels(container, labels);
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

    private static <T> T findComponent(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container container) {
                T found = findComponent(container, type);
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

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) layout(nested);
        }
    }
}
