package com.cybertrace.ui.theme;

import java.awt.Color;

public final class CTColors {
    // Background colors
    public static final Color BG_PRIMARY = decode("#090909");
    public static final Color BG_SIDEBAR = decode("#111111");
    public static final Color BG_CARD = decode("#151515");
    public static final Color BG_SURFACE = decode("#202020");

    // Border
    public static final Color BORDER_SUBTLE = decode("#303030");

    // Accent
    public static final Color ACCENT_RED = decode("#FF321F");

    // Text
    public static final Color TEXT_PRIMARY = decode("#EDEDED");
    public static final Color TEXT_SECONDARY = decode("#A5A5A5");
    public static final Color TEXT_MUTED = decode("#6A6A6A");

    // Status colors
    public static final Color STATUS_CRITICAL = decode("#FF321F");
    public static final Color STATUS_HIGH = decode("#FF6B35");
    public static final Color STATUS_MEDIUM = decode("#F5A623");
    public static final Color STATUS_LOW = decode("#4A90D9");
    public static final Color STATUS_INFO = decode("#6B7280");
    public static final Color STATUS_SUCCESS = decode("#24B56A");
    public static final Color STATUS_WARNING = decode("#F5A623");

    // Focus
    public static final Color FOCUS_RING = decode("#FF321F");

    private CTColors() {}

    private static Color decode(String hex) {
        return Color.decode(hex);
    }
}