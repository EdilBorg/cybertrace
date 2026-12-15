package com.cybertrace.ui.theme;

import java.awt.Color;

public final class CTColors {
    public static final Color BG_PRIMARY = decode("#090909");
    public static final Color BG_SIDEBAR = decode("#111111");
    public static final Color BG_CARD = decode("#151515");
    public static final Color BG_SURFACE = decode("#202020");
    public static final Color BG_HOVER = decode("#262626");
    public static final Color BG_INSET = decode("#0F0F0F");
    public static final Color BG_NAV_HOVER = decode("#191919");

    public static final Color BORDER_SUBTLE = decode("#303030");
    public static final Color BORDER_HOVER = decode("#404040");
    public static final Color BORDER_ROW = decode("#242424");

    public static final Color ACCENT_RED = decode("#FF321F");
    public static final Color ACCENT_ACTION = decode("#C92A1B");
    public static final Color ACCENT_ACTION_HOVER = decode("#D32B1B");
    public static final Color ACCENT_ACTION_PRESSED = decode("#B32618");
    public static final Color ACCENT_DANGER = decode("#B32618");
    public static final Color ACCENT_DANGER_HOVER = decode("#9E1F13");
    public static final Color ACCENT_DANGER_PRESSED = decode("#871A10");

    public static final Color TEXT_PRIMARY = decode("#EDEDED");
    public static final Color TEXT_SECONDARY = decode("#A5A5A5");
    public static final Color TEXT_MUTED = decode("#6A6A6A");
    public static final Color TEXT_PLACEHOLDER = decode("#8A8A8A");

    public static final Color STATUS_CRITICAL = decode("#FF321F");
    public static final Color STATUS_HIGH = decode("#FF6B35");
    public static final Color STATUS_MEDIUM = decode("#F5A623");
    public static final Color STATUS_LOW = decode("#4A90D9");
    public static final Color STATUS_INFO = decode("#6B7280");
    public static final Color STATUS_SUCCESS = decode("#24B56A");
    public static final Color STATUS_WARNING = decode("#F5A623");

    public static final Color FOCUS_RING = decode("#FF321F");
    public static final Color FOCUS_RING_SOFT = new Color(255, 50, 31, 72);
    public static final Color OVERLAY = new Color(0, 0, 0, 184);
    public static final Color WHITE = Color.WHITE;

    private CTColors() {}

    public static Color tint(Color color, float alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(alpha * 255));
    }

    public static Color blend(Color base, Color overlay, float alpha) {
        int r = Math.round(base.getRed() * (1 - alpha) + overlay.getRed() * alpha);
        int g = Math.round(base.getGreen() * (1 - alpha) + overlay.getGreen() * alpha);
        int b = Math.round(base.getBlue() * (1 - alpha) + overlay.getBlue() * alpha);
        return new Color(r, g, b);
    }

    private static Color decode(String hex) {
        return Color.decode(hex);
    }
}
