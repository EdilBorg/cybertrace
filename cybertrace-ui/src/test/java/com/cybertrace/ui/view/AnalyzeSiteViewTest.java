package com.cybertrace.ui.view;

import com.cybertrace.ui.component.CTTextField;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyzeSiteViewTest {

    @Test
    void constructor_buildsPanelsWithoutSelfAddedComponents() throws Exception {
        final AnalyzeSiteView[] holder = new AnalyzeSiteView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new AnalyzeSiteView());

        AnalyzeSiteView view = holder[0];
        assertNotNull(view);
        assertNoSelfAddedComponents(view);
    }

    @Test
    void pathFields_areAddedToTheirRespectivePanels() throws Exception {
        final AnalyzeSiteView[] holder = new AnalyzeSiteView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new AnalyzeSiteView());

        CTTextField allowed = findTextFieldByLabel(holder[0], "Paths permitidos (um por linha)");
        CTTextField excluded = findTextFieldByLabel(holder[0], "Paths excluídos (regex)");

        assertNotNull(allowed, "allowed paths field must be present in the view");
        assertNotNull(excluded, "excluded paths field must be present in the view");
        assertNotNull(allowed.getParent());
        assertNotNull(excluded.getParent());
        assertNotSame(allowed, allowed.getParent());
        assertNotSame(excluded, excluded.getParent());
        assertNotSame(allowed.getParent(), excluded.getParent());
        assertTrue(hasDescendantLabel(allowed.getParent(), "Permitidos:"));
        assertTrue(hasDescendantLabel(excluded.getParent(), "Excluídos:"));
    }

    private static CTTextField findTextFieldByLabel(Container root, String labelText) {
        for (Component child : root.getComponents()) {
            if (child instanceof CTTextField field && hasDescendantLabel(field, labelText)) {
                return field;
            }
            if (child instanceof Container container) {
                CTTextField found = findTextFieldByLabel(container, labelText);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean hasDescendantLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && text.equals(label.getText())) {
                return true;
            }
            if (child instanceof Container container && hasDescendantLabel(container, text)) {
                return true;
            }
        }
        return false;
    }

    static void assertNoSelfAddedComponents(Container root) {
        List<Component> descendants = new ArrayList<>();
        collectDescendants(root, descendants);
        for (Component child : descendants) {
            assertNotSame(child, child.getParent(), "component added to itself");
            Container parent = child.getParent();
            while (parent != null) {
                assertNotSame(child, parent, "component added to one of its descendants");
                parent = parent.getParent();
            }
        }
    }

    private static void collectDescendants(Container root, List<Component> result) {
        for (Component child : root.getComponents()) {
            result.add(child);
            if (child instanceof Container container) {
                collectDescendants(container, result);
            }
        }
    }
}
