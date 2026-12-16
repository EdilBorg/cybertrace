package com.cybertrace.ui.view;

import com.cybertrace.ui.component.CTTextField;
import com.cybertrace.ui.component.CTButton;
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
    void mainFields_arePresentInInputCard() throws Exception {
        final AnalyzeSiteView[] holder = new AnalyzeSiteView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new AnalyzeSiteView());

        CTTextField urlField = findCTTextFieldByLabel(holder[0], "URL do website");
        JCheckBox attestationCheck = findComponentByType(holder[0], JCheckBox.class, "Confirmo que tenho autorização");
        CTButton startButton = findComponentByType(holder[0], CTButton.class, "Iniciar análise");

        assertNotNull(urlField, "URL field must be present in the view");
        assertNotNull(attestationCheck, "Attestation checkbox must be present in the view");
        assertNotNull(startButton, "Start button must be present in the view");
    }

    private static CTTextField findCTTextFieldByLabel(Container root, String labelText) {
        for (Component child : root.getComponents()) {
            if (child instanceof CTTextField field) {
                // Check if this CTTextField has the label we're looking for
                JLabel label = findLabelInComponent(field, labelText);
                if (label != null) return field;
            }
            if (child instanceof Container container) {
                CTTextField found = findCTTextFieldByLabel(container, labelText);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JLabel findLabelInComponent(Component root, String text) {
        if (root instanceof JLabel label && text.equals(label.getText())) {
            return label;
        }
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                JLabel found = findLabelInComponent(child, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static <T extends Component> T findComponentByType(Container root, Class<T> type, String textFragment) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                T component = type.cast(child);
                String text = getComponentText(component);
                if (text != null && text.contains(textFragment)) {
                    return component;
                }
            }
            if (child instanceof Container container) {
                T found = findComponentByType(container, type, textFragment);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String getComponentText(Component component) {
        if (component instanceof JCheckBox cb) {
            return cb.getText();
        }
        if (component instanceof CTButton btn) {
            return btn.getText();
        }
        if (component instanceof JCheckBox cb2) {
            return cb2.getText();
        }
        if (component instanceof JLabel label) {
            return label.getText();
        }
        if (component instanceof AbstractButton btn) {
            return btn.getText();
        }
        return null;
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