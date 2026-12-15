package com.cybertrace.app.di;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ModuleTest {

    @TempDir
    Path tempHome;

    @Test
    void initialization_reusesSingleNavigationController() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
            "graphical environment is required to initialize MainFrame");

        String originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempHome.toString());
        AtomicReference<Module> holder = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    holder.set(new Module());
                } catch (Throwable t) {
                    error.set(t);
                }
            });
            if (error.get() != null) {
                fail("Module initialization failed", error.get());
            }

            Module module = holder.get();
            assertNotNull(module);
            assertNotNull(module.navController);
            assertNotNull(module.mainFrame);
            assertSame(module.mainFrame.getNavController(), module.navController);
        } finally {
            Module module = holder.get();
            if (module != null) {
                SwingUtilities.invokeAndWait(() -> {
                    module.mainFrame.dispose();
                    module.shutdown();
                });
            }
            System.setProperty("user.home", originalHome);
        }
    }
}
