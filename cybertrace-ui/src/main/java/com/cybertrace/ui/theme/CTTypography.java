package com.cybertrace.ui.theme;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

public final class CTTypography {
    private static final String FALLBACK_MONO = "Consolas";
    private static final String FALLBACK_SYSTEM = "System";

    private static Font jetBrainsMono;
    private static Font systemFont;

    static {
        try (var stream = CTTypography.class.getResourceAsStream("/fonts/JetBrainsMono-Regular.ttf")) {
            if (stream != null) {
                jetBrainsMono = Font.createFont(Font.TRUETYPE_FONT, stream);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(jetBrainsMono);
            }
        } catch (Exception e) {
            jetBrainsMono = new Font(FALLBACK_MONO, Font.PLAIN, 12);
        }
        systemFont = new Font(FALLBACK_SYSTEM, Font.PLAIN, 13);
    }

    public static Font display() { return monoFont(Font.BOLD, 28f); }
    public static Font titlePage() { return monoFont(Font.BOLD, 20f); }
    public static Font headingLg() { return monoFont(Font.BOLD, 18f); }
    public static Font headingMd() { return monoFont(Font.BOLD, 15f); }
    public static Font headingSm() { return monoFont(Font.BOLD, 12f); }
    public static Font bodyLg() { return systemFont.deriveFont(14f); }
    public static Font body() { return systemFont.deriveFont(13f); }
    public static Font bodySm() { return systemFont.deriveFont(12f); }
    public static Font label() { return systemFont.deriveFont(Font.BOLD, 11f); }
    public static Font caption() { return systemFont.deriveFont(11f); }
    public static Font mono() { return monoFont(Font.PLAIN, 12f); }
    public static Font monoBold() { return monoFont(Font.BOLD, 12f); }
    public static Font button() { return systemFont.deriveFont(Font.BOLD, 13f); }

    private static Font monoFont(int style, float size) {
        if (jetBrainsMono != null) {
            return jetBrainsMono.deriveFont(style, size);
        }
        return new Font("Monospaced", style, Math.round(size));
    }

    private CTTypography() {}
}
