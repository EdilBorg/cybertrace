package com.cybertrace.ui.view;

import com.cybertrace.ui.component.CTCard;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewsSmokeTest {

    @Test
    void allViews_canBeBuiltOnEdt() throws Exception {
        List<JPanel> views = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> {
            views.add(new DashboardView());
            views.add(new AnalyzeSiteView());
            views.add(new SitesView());
            views.add(new VulnerabilitiesView());
            views.add(new HistoryView());
            views.add(new ReportsView());
            views.add(new SettingsView());
        });

        for (JPanel view : views) {
            assertNotNull(view);
            assertTrue(view.getComponentCount() > 0, "view should contain components");
            AnalyzeSiteViewTest.assertNoSelfAddedComponents(view);
        }
    }

    @Test
    void dashboard_containsStatCardsInStatsRow() throws Exception {
        final DashboardView[] holder = new DashboardView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new DashboardView());

        List<CTCard> cards = new ArrayList<>();
        collectCards(holder[0], cards);

        long statCards = cards.stream()
            .filter(card -> card.getPreferredSize().width == 150
                && card.getPreferredSize().height == 100)
            .count();
        assertEquals(7, statCards);
    }

    @Test
    void cards_useContentPanelLayoutInsteadOfOuterLayout() throws Exception {
        List<JPanel> views = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> {
            views.add(new DashboardView());
            views.add(new AnalyzeSiteView());
            views.add(new SettingsView());
        });

        for (JPanel view : views) {
            List<CTCard> cards = new ArrayList<>();
            collectCards(view, cards);
            for (CTCard card : cards) {
                assertTrue(card.getLayout() instanceof BorderLayout || card.getLayout() instanceof FlowLayout,
                    "outer card layout must remain the CTCard layout");
                assertNotNull(card.getContentPanel().getLayout());
            }
        }
    }

    private static void collectCards(Container root, List<CTCard> result) {
        for (Component child : root.getComponents()) {
            if (child instanceof CTCard card) {
                result.add(card);
            }
            if (child instanceof Container container) {
                collectCards(container, result);
            }
        }
    }
}
