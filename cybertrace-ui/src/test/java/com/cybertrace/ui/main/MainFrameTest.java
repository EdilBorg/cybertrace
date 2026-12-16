package com.cybertrace.ui.main;

import com.cybertrace.core.port.CredentialStore;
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
        CredentialStore mockCredentialStore = new CredentialStore() {
            @Override public void store(String providerId, String apiKey) {}
            @Override public String retrieve(String providerId) { return null; }
            @Override public void delete(String providerId) {}
            @Override public boolean exists(String providerId) { return false; }
            @Override public void rotateMasterPassword(char[] oldPassword, char[] newPassword) {}
        };
        SwingUtilities.invokeAndWait(() -> ref.set(new MainFrame(
            null, null, null, null, null, null, null, null, mockCredentialStore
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
    void topBar_heightFitsTypographyAndCentersRefreshAction() throws Exception {
        MainFrame frame = createFrame();
        try {
            SwingUtilities.invokeAndWait(() -> {
                frame.setSize(1280, 800);
                layout(frame.getContentPane());
            });

            JPanel topBar = findComponentByName(frame.getContentPane(), "topBar", JPanel.class);
            JLabel title = findComponentByName(frame.getContentPane(), "pageTitle", JLabel.class);
            JLabel subtitle = findComponentByName(frame.getContentPane(), "pageSubtitle", JLabel.class);
            JButton refresh = findComponentByName(frame.getContentPane(), "refreshButton", JButton.class);
            assertNotNull(topBar);
            assertNotNull(title);
            assertNotNull(subtitle);
            assertNotNull(refresh);

            int required = title.getPreferredSize().height + subtitle.getPreferredSize().height + 2 * 12;
            assertTrue(topBar.getPreferredSize().height >= required,
                "top bar height must be derived from title, subtitle and padding");
            assertTrue(topBar.getHeight() >= topBar.getPreferredSize().height,
                "laid out top bar must not be shorter than its calculated height");

            int titleTop = yIn(topBar, title);
            int subtitleTop = yIn(topBar, subtitle);
            assertTrue(titleTop >= 12, "title must not touch the top edge");
            assertTrue(subtitleTop >= titleTop + title.getHeight(),
                "subtitle must not overlap the title");
            assertTrue(yIn(topBar, refresh) + refresh.getHeight() <= topBar.getHeight(),
                "refresh action must stay inside the top bar");

            int refreshCenter = yIn(topBar, refresh) + refresh.getHeight() / 2;
            assertTrue(Math.abs(refreshCenter - topBar.getHeight() / 2) <= 2,
                "refresh action must be vertically centered");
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

    private static <T> T findComponentByName(Container root, String name, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child) && name.equals(child.getName())) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T found = findComponentByName(container, name, type);
                if (found != null) return found;
            }
        }
        return null;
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
