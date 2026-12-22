/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.theme;

import com.natzxdev.orityclient.config.OrityConfig;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/**
 * Holds the five built-in palettes and the active one, and draws the custom GUI with it.
 * Colors come from the OrityClient design spec; Frost Glass is translucent.
 */
public final class OrityThemeManager {
    public static OrityThemeManager get() { return INSTANCE; }

    public static final OrityTheme MIDNIGHT = new OrityTheme("midnight", "orityclient.theme.midnight",
            rgb(0x0F1117), rgb(0x171A23), rgb(0x1F2330), rgb(0x2A2F3E), rgb(0x38BDF8), rgb(0xE6EAF2), rgb(0x8A93A6), false);
    public static final OrityTheme EMERALD = new OrityTheme("emerald", "orityclient.theme.emerald",
            rgb(0x090D0B), rgb(0x111815), rgb(0x18221E), rgb(0x23312B), rgb(0x10B981), rgb(0xE4F0EA), rgb(0x84968D), false);
    public static final OrityTheme CRIMSON = new OrityTheme("crimson", "orityclient.theme.crimson",
            rgb(0x121212), rgb(0x1B1B1C), rgb(0x252526), rgb(0x333335), rgb(0xF43F5E), rgb(0xF1ECEC), rgb(0x9A9496), false);
    public static final OrityTheme AMETHYST = new OrityTheme("amethyst", "orityclient.theme.amethyst",
            rgb(0x130F1D), rgb(0x1B1628), rgb(0x251E36), rgb(0x332A49), rgb(0xA855F7), rgb(0xEEE8F8), rgb(0x9990AD), false);
    public static final OrityTheme FROST = new OrityTheme("frost", "orityclient.theme.frost",
            argb(0x99, 0x10141C), argb(0x66, 0xFFFFFF), argb(0x88, 0xFFFFFF), argb(0x55, 0xFFFFFF), rgb(0x7DD3FC), rgb(0xFFFFFF), argb(0xBB, 0xFFFFFF), true);

    // Must stay below the theme constants: the constructor reads them.
    private static final OrityThemeManager INSTANCE = new OrityThemeManager();

    private final List<OrityTheme> all = List.of(MIDNIGHT, EMERALD, CRIMSON, AMETHYST, FROST);
    private OrityTheme current = MIDNIGHT;

    public List<OrityTheme> all() { return all; }
    public OrityTheme current() { return current; }

    public void setById(String id) {
        for (OrityTheme t : all) {
            if (t.id().equals(id)) { current = t; return; }
        }
        current = MIDNIGHT;
    }

    public OrityTheme cycle() {
        current = all.get((all.indexOf(current) + 1) % all.size());
        OrityConfig.get().theme = current.id();
        OrityConfig.save();
        return current;
    }

    // ---- Drawing helpers (plain fills only, so opening the menu costs almost nothing) ----

    public void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, current.surface());
        outline(g, x, y, w, h, current.border());
    }

    public void panelHover(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, current.surfaceHover());
        outline(g, x, y, w, h, current.accent());
    }

    public void screenBackground(GuiGraphics g, int w, int h) {
        // Frost Glass lets the blurred game world show through; Screen#renderBlurredBackground draws the blur.
        g.fill(0, 0, w, h, current.background());
    }

    public void toggle(GuiGraphics g, int x, int y, boolean on) {
        g.fill(x, y, x + 24, y + 12, on ? current.accent() : current.border());
        int knob = on ? x + 14 : x + 2;
        g.fill(knob, y + 2, knob + 8, y + 10, current.text());
    }

    public void slider(GuiGraphics g, int x, int y, int w, double value01) {
        g.fill(x, y + 4, x + w, y + 6, current.border());
        int filled = (int) (w * Math.max(0, Math.min(1, value01)));
        g.fill(x, y + 4, x + filled, y + 6, current.accent());
        g.fill(x + filled - 3, y, x + filled + 3, y + 10, current.text());
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    public static int rgb(int hex) { return 0xFF000000 | hex; }
    public static int argb(int alpha, int hex) { return (alpha << 24) | (hex & 0xFFFFFF); }
}
