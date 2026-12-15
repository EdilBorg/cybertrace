package com.cybertrace.ui.main;

import com.cybertrace.ui.component.CTSidebar;
import com.cybertrace.ui.view.AnalyzeSiteView;
import com.cybertrace.ui.view.DashboardView;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MainFrameTest {

    @BeforeAll
    static void requireDisplay() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
            "graphical environment is required to test MainFrame");
    }

    private MainFrame createFrame() throws Exception {
        AtomicReference<MainFrame> ref = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> ref.set(new MainFrame(
            null, null, null, null, null, null, null, null
        )));
        return ref.get();
    }

    @Test
    void constructor_initializesWindowSidebarAndDashboard() throws Exception {
        MainFrame frame = createFrame();
        try {
            assertNotNull(frame.getNavController());
            assertNotNull(findComponent(frame.getContentPane(), CTSidebar.class));
            DashboardView dashboard = findComponent(frame.getContentPane(), DashboardView.class);
            assertNotNull(dashboard);
            assertTrue(dashboard.isVisible(), "dashboard should be the initial visible view");
            assertTrue(frame.getMinimumSize().width >= 900);
            assertTrue(frame.getMinimumSize().height >= 600);
        } finally {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void navigation_switchesBetweenExistingViews() throws Exception {
        MainFrame frame = createFrame();
        try {
            String[] sections = {"dashboard", "analyze", "sites", "vulnerabilities", "history", "reports", "settings"};
            for (String section : sections) {
                SwingUtilities.invokeAndWait(() -> frame.getNavController().navigateTo(section));
            }

            SwingUtilities.invokeAndWait(() -> frame.getNavController().navigateTo("analyze"));
            AnalyzeSiteView analyzeView = findComponent(frame.getContentPane(), AnalyzeSiteView.class);
            assertNotNull(analyzeView);
            assertTrue(analyzeView.isVisible());

            SwingUtilities.invokeAndWait(() -> frame.getNavController().navigateTo("dashboard"));
            DashboardView dashboardView = findComponent(frame.getContentPane(), DashboardView.class);
            assertNotNull(dashboardView);
            assertTrue(dashboardView.isVisible());
        } finally {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void frame_canBeShownAndResized() throws Exception {
        MainFrame frame = createFrame();
        try {
            SwingUtilities.invokeAndWait(() -> {
                frame.setSize(1024, 768);
                frame.setVisible(true);
                frame.setSize(1200, 800);
            });
            assertTrue(frame.isShowing());
            assertTrue(frame.isVisible());
            assertEquals(1200, frame.getWidth());
            assertEquals(800, frame.getHeight());
        } finally {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    private static <T> T findComponent(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T found = findComponent(container, type);
                if (found != null) return found;
            }
        }
        return null;
    }
}
