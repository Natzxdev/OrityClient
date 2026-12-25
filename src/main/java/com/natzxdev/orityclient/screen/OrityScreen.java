/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.screen;

import com.natzxdev.orityclient.OrityClient;
import com.natzxdev.orityclient.config.OrityConfig;
import com.natzxdev.orityclient.fullbright.FullbrightManager;
import com.natzxdev.orityclient.performance.FrameCounter;
import com.natzxdev.orityclient.performance.PerformanceManager;
import com.natzxdev.orityclient.performance.PerformanceManager.Preset;
import com.natzxdev.orityclient.render.RenderBackendManager;
import com.natzxdev.orityclient.theme.OrityTheme;
import com.natzxdev.orityclient.theme.OrityThemeManager;
import com.natzxdev.orityclient.util.OptionUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

/**
 * The OrityClient settings screen: header with live status, tabs on the left, option cards in the middle,
 * search, and the active theme applied to everything.
 * Controls are vanilla widgets (so touch, mouse and keyboard all work) drawn invisible, with the themed
 * visuals painted over them. Rows scroll by page with the arrow buttons or the mouse wheel.
 */
public final class OrityScreen extends Screen {
    private static final int ROW_H = 22;
    private static final int GAP = 3;
    private static final int HEADER_H = 28;
    private static int presetIdx = 1;

    private enum Tab { PERFORMANCE, VIDEO, UTILITIES, THEME, ABOUT }

    private final Screen parent;
    private Tab tab = Tab.PERFORMANCE;
    private final List<Row> rows = new ArrayList<>();
    private final List<Button> tabButtons = new ArrayList<>();
    private EditBox search;
    private String query = "";
    private int scroll;
    private int sidebarW, contentX, contentW, viewTop, viewBottom, perPage;
    private String notice = "";
    private long noticeUntil;
    private boolean pendingRefresh;

    public OrityScreen(Screen parent) {
        super(Component.translatable("orityclient.title"));
        this.parent = parent;
    }

    // ------------------------------------------------------------------ layout

    @Override
    protected void init() {
        sidebarW = Math.max(72, Math.min(112, width / 5));
        contentX = sidebarW + 8;
        contentW = width - contentX - 24;
        viewTop = HEADER_H + 6;
        viewBottom = height - 16;
        perPage = Math.max(1, (viewBottom - viewTop + GAP) / (ROW_H + GAP));

        tabButtons.clear();
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            final Tab target = tabs[i];
            Button b = Button.builder(Component.empty(), x -> selectTab(target))
                    .bounds(4, viewTop + i * 23, sidebarW - 4, 20).build();
            b.setAlpha(0f);
            tabButtons.add(addRenderableWidget(b));
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(4, height - 26, sidebarW - 4, 20).build());
        addRenderableWidget(Button.builder(Component.literal("^"), b -> page(-1))
                .bounds(contentX + contentW + 6, viewTop, 14, 16).build());
        addRenderableWidget(Button.builder(Component.literal("v"), b -> page(1))
                .bounds(contentX + contentW + 6, viewBottom - 16, 14, 16).build());

        search = new EditBox(font, width - 142, 5, 134, 18, Component.translatable("orityclient.search"));
        search.setHint(Component.translatable("orityclient.search"));
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            scroll = 0;
            pendingRefresh = true;
        });
        addRenderableWidget(search);

        rows.clear();
        refreshRows();
    }

    private void selectTab(Tab target) {
        tab = target;
        query = "";
        if (search != null) search.setValue("");
        scroll = 0;
        pendingRefresh = true;
    }

    private void page(int dir) {
        scroll += dir * Math.max(1, perPage - 1);
        layoutRows();
    }

    private void refreshRows() {
        pendingRefresh = false;
        for (Row r : rows) {
            if (r.widget != null) removeWidget(r.widget);
        }
        rows.clear();
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            rows.addAll(build(tab));
        } else {
            for (Tab t : Tab.values()) {
                for (Row r : build(t)) {
                    if (r.label().toLowerCase(Locale.ROOT).contains(q)) rows.add(r);
                }
            }
        }
        for (Row r : rows) {
            if (r.widget != null) addRenderableWidget(r.widget);
        }
        layoutRows();
    }

    private void layoutRows() {
        scroll = Mth.clamp(scroll, 0, Math.max(0, rows.size() - perPage));
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            boolean visible = i >= scroll && i < scroll + perPage;
            if (r.widget == null) continue;
            r.widget.visible = visible;
            if (visible) r.place(contentX, viewTop + (i - scroll) * (ROW_H + GAP), contentW);
        }
    }

    private void notice(String text) {
        notice = text;
        noticeUntil = System.currentTimeMillis() + 3500;
    }

    // ------------------------------------------------------------------ content

    private List<Row> build(Tab t) {
        List<Row> l = new ArrayList<>();
        Minecraft mc = minecraft;
        Options o = mc.options;
        OrityConfig c = OrityConfig.get();
        FullbrightManager fb = FullbrightManager.get();
        OrityThemeManager tm = OrityThemeManager.get();

        switch (t) {
            case PERFORMANCE -> {
                List<String> presetKeys = new ArrayList<>();
                for (Preset p : Preset.values()) presetKeys.add("orityclient.preset." + p.cli);
                l.add(new CycleRow("preset", presetKeys, () -> presetIdx, i -> {
                    presetIdx = i;
                    PerformanceManager.get().apply(mc, Preset.values()[i]);
                    notice(I18n.get("orityclient.ui.applied", I18n.get(presetKeys.get(i))));
                    pendingRefresh = true;
                }));
                l.add(new ButtonRow("autodetect", "orityclient.ui.run", () -> {
                    Preset p = PerformanceManager.get().detect();
                    PerformanceManager.get().apply(mc, p);
                    presetIdx = p.ordinal();
                    notice(I18n.get("orityclient.ui.applied", I18n.get("orityclient.preset." + p.cli)));
                    pendingRefresh = true;
                }));
                l.add(new ToggleRow("dynfps", () -> c.dynamicFps, b -> { c.dynamicFps = b; OrityConfig.save(); }));
                l.add(new SliderRow("dynfps_limit", 10, 60, 5, () -> c.dynamicFpsLimit,
                        v -> { c.dynamicFpsLimit = v; OrityConfig.save(); }, v -> String.valueOf(v)));
                l.add(new ToggleRow("adaptive", () -> c.adaptiveRd, b -> { c.adaptiveRd = b; OrityConfig.save(); }));
                l.add(new SliderRow("adaptive_target", 20, 120, 5, () -> c.adaptiveTargetFps,
                        v -> { c.adaptiveTargetFps = v; OrityConfig.save(); }, v -> String.valueOf(v)));
                l.add(new SliderRow("adaptive_max", 4, 32, 1, () -> c.adaptiveMaxRd,
                        v -> { c.adaptiveMaxRd = v; OrityConfig.save(); }, v -> String.valueOf(v)));
                l.add(new ToggleRow("freemem", () -> c.freeMemory, b -> { c.freeMemory = b; OrityConfig.save(); }));
                l.add(new ToggleRow("autopickup", () -> c.autoPickup, b -> { c.autoPickup = b; OrityConfig.save(); }));
                l.add(new ToggleRow("smoothchunks", () -> c.smoothChunks, b -> { c.smoothChunks = b; OrityConfig.save(); }));
                l.add(new ToggleRow("entcull", () -> c.entityCulling, b -> { c.entityCulling = b; OrityConfig.save(); }));
                l.add(new ToggleRow("entocc", () -> c.entityOcclusion, b -> { c.entityOcclusion = b; OrityConfig.save(); }));
                l.add(new SliderRow("entcull_dist", 32, 256, 16, () -> c.entityCullDistance,
                        v -> { c.entityCullDistance = v; OrityConfig.save(); }, v -> String.valueOf(v)));
                l.add(new ToggleRow("partcull", () -> c.particleCulling, b -> { c.particleCulling = b; OrityConfig.save(); }));
                l.add(new SliderRow("partcull_dist", 16, 128, 8, () -> c.particleDistance,
                        v -> { c.particleDistance = v; OrityConfig.save(); }, v -> String.valueOf(v)));
            }
            case VIDEO -> {
                l.add(new SliderRow("rd", 2, 32, 1, () -> o.renderDistance().get(),
                        v -> o.renderDistance().set(v), v -> String.valueOf(v)));
                l.add(new SliderRow("sd", 5, 32, 1, () -> o.simulationDistance().get(),
                        v -> o.simulationDistance().set(v), v -> String.valueOf(v)));
                l.add(new SliderRow("maxfps", 10, 260, 10, () -> o.framerateLimit().get(),
                        v -> o.framerateLimit().set(v),
                        v -> v >= 260 ? I18n.get("orityclient.opt.unlimited") : String.valueOf(v)));
                l.add(new ToggleRow("vsync", () -> o.enableVsync().get(), b -> o.enableVsync().set(b)));
                l.add(new CycleRow("particles",
                        List.of("orityclient.opt.p.all", "orityclient.opt.p.decreased", "orityclient.opt.p.minimal"),
                        () -> OptionUtil.ordinal(o.particles()), i -> OptionUtil.setOrdinal(o.particles(), i)));
                l.add(new CycleRow("clouds",
                        List.of("orityclient.opt.c.off", "orityclient.opt.c.fast", "orityclient.opt.c.fancy"),
                        () -> OptionUtil.ordinal(o.cloudStatus()), i -> OptionUtil.setOrdinal(o.cloudStatus(), i)));
                l.add(new ToggleRow("ao", () -> o.ambientOcclusion().get(), b -> o.ambientOcclusion().set(b)));
                l.add(new ToggleRow("shadows", () -> o.entityShadows().get(), b -> o.entityShadows().set(b)));
                l.add(new SliderRow("blend", 0, 7, 1, () -> o.biomeBlendRadius().get(),
                        v -> o.biomeBlendRadius().set(v), v -> String.valueOf(v)));
                l.add(new SliderRow("entdist", 50, 500, 10,
                        () -> (int) Math.round(o.entityDistanceScaling().get() * 100.0),
                        v -> o.entityDistanceScaling().set(v / 100.0), v -> v + "%"));
                l.add(new SliderRow("mip", 0, 4, 1, () -> o.mipmapLevels().get(),
                        v -> o.mipmapLevels().set(v), v -> String.valueOf(v)));
            }
            case UTILITIES -> {
                l.add(new ToggleRow("fb", fb::isEnabled, b -> { if (b != fb.isEnabled()) fb.toggle(mc); }));
                l.add(new CycleRow("fbmode",
                        List.of("orityclient.opt.fbmode.auto", "orityclient.fullbright.mode.vanilla",
                                "orityclient.fullbright.mode.shader"),
                        () -> fb.isAuto() ? 0 : (fb.mode() == FullbrightManager.Mode.VANILLA ? 1 : 2),
                        i -> {
                            fb.setAuto(i == 0);
                            if (i == 1) fb.setMode(FullbrightManager.Mode.VANILLA);
                            if (i == 2) fb.setMode(FullbrightManager.Mode.SHADER_COMPATIBLE);
                        }));
                l.add(new SliderRow("fbint", 0, 100, 5, fb::intensity, fb::setIntensity, v -> v + "%"));
                l.add(new CycleRow("backend", List.of("orityclient.backend.opengl", "orityclient.backend.vulkan"),
                        () -> "VULKAN".equals(c.backend) ? 1 : 0,
                        i -> RenderBackendManager.get().request(RenderBackendManager.Type.values()[i])));
                l.add(new InfoRow(null, I18n.get("orityclient.ui.compat", PerformanceManager.get().rendererLabel())));
                String light = FabricLoader.getInstance().isModLoaded("scalablelux") ? "ScalableLux"
                        : FabricLoader.getInstance().isModLoaded("starlight") ? "Starlight" : "Vanilla";
                l.add(new InfoRow(null, I18n.get("orityclient.ui.light", light)));
            }
            case THEME -> {
                for (OrityTheme th : tm.all()) l.add(new ThemeRow(th));
            }
            case ABOUT -> {
                l.add(new InfoRow(null, "OrityClient " + modVersion("orityclient") + "  |  Minecraft " + modVersion("minecraft")));
                l.add(new InfoRow(null, I18n.get("orityclient.ui.unofficial")));
                l.add(new LinkRow("link_repo", OrityClient.REPO_URL));
                l.add(new LinkRow("link_author", OrityClient.AUTHOR_URL));
                l.add(new LinkRow("link_site", "https://ority.site"));
                l.add(new LinkRow("link_launcher", "https://github.com/Natzxdev/Ority-Launcher"));
                l.add(new LinkRow("link_donate", OrityClient.DONATE_URL));
            }
        }
        return l;
    }

    private static String modVersion(String id) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        if (pendingRefresh) refreshRows();
        OrityThemeManager tm = OrityThemeManager.get();
        OrityTheme t = tm.current();

        tm.screenBackground(g, width, height);

        // header
        g.fill(0, 0, width, HEADER_H, t.surface());
        g.fill(0, HEADER_H - 1, width, HEADER_H, t.border());
        g.drawString(font, "OrityClient", 8, 10, t.accent());
        int fps = FrameCounter.fps();
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        String status = "FPS " + (fps > 0 ? String.valueOf(fps) : "-") + "  |  RAM " + usedMb + "/" + maxMb
                + " MB  |  " + PerformanceManager.get().rendererLabel();
        int statusX = 8 + font.width("OrityClient") + 14;
        int room = width - 150 - statusX;
        if (room > 40) g.drawString(font, font.plainSubstrByWidth(status, room), statusX, 10, t.textMuted());

        // sidebar
        g.fill(0, HEADER_H, sidebarW, height, t.surface());
        g.fill(sidebarW, HEADER_H, sidebarW + 1, height, t.border());
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabButtons.size(); i++) {
            Button b = tabButtons.get(i);
            boolean sel = tabs[i] == tab && query.isEmpty();
            boolean hov = b.isHoveredOrFocused();
            if (sel || hov) g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), t.surfaceHover());
            if (sel) g.fill(b.getX(), b.getY(), b.getX() + 2, b.getY() + b.getHeight(), t.accent());
            String name = I18n.get("orityclient.tab." + tabs[i].name().toLowerCase(Locale.ROOT));
            g.drawString(font, font.plainSubstrByWidth(name, b.getWidth() - 12), b.getX() + 8, b.getY() + 6,
                    sel ? t.accent() : t.text());
        }

        // rows
        Row hover = null;
        int end = Math.min(rows.size(), scroll + perPage);
        for (int i = scroll; i < end; i++) {
            Row r = rows.get(i);
            int y = viewTop + (i - scroll) * (ROW_H + GAP);
            boolean over = mx >= contentX && mx < contentX + contentW && my >= y && my < y + ROW_H;
            if (over) hover = r;
            g.fill(contentX, y, contentX + contentW, y + ROW_H, over ? t.surfaceHover() : t.surface());
            if (over) g.fill(contentX, y, contentX + 2, y + ROW_H, t.accent());
            String label = r.label();
            int space = contentW - r.controlSpace() - 16;
            g.drawString(font, font.plainSubstrByWidth(label, space), contentX + 8, y + (ROW_H - 8) / 2,
                    r.muted ? t.textMuted() : t.text());
            r.draw(g, t, tm);
        }
        if (rows.isEmpty()) {
            g.drawString(font, I18n.get("orityclient.ui.noresults"), contentX + 8, viewTop + 6, t.textMuted());
        }

        // footer: notice or description of the hovered row
        String footer = System.currentTimeMillis() < noticeUntil ? notice : (hover != null ? hover.desc() : "");
        boolean isNotice = System.currentTimeMillis() < noticeUntil;
        if (!footer.isEmpty()) {
            g.drawString(font, font.plainSubstrByWidth(footer, width - contentX - 8), contentX, height - 11,
                    isNotice ? t.accent() : t.textMuted());
        }

        super.render(g, mx, my, pt);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY);
        layoutRows();
        return true;
    }

    @Override
    public void onClose() {
        OrityConfig.save();
        if (minecraft != null) {
            PerformanceManager.get().restore(minecraft);
            minecraft.options.save();
            minecraft.setScreen(parent);
        }
    }

    // ------------------------------------------------------------------ rows

    private abstract class Row {
        final String key;
        AbstractWidget widget;
        boolean muted;

        Row(String key) { this.key = key; }

        String label() { return I18n.get("orityclient.opt." + key); }

        String desc() {
            String k = "orityclient.opt." + key + ".desc";
            return I18n.exists(k) ? I18n.get(k) : "";
        }

        int controlSpace() { return widget == null ? 0 : widget.getWidth() + 14; }

        void place(int x, int y, int w) {
            if (widget == null) return;
            widget.setX(x + w - widget.getWidth() - 6);
            widget.setY(y + (ROW_H - widget.getHeight()) / 2);
        }

        void tip(AbstractWidget w) {
            String d = desc();
            if (!d.isEmpty()) w.setTooltip(Tooltip.create(Component.literal(d)));
        }

        abstract void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm);
    }

    private final class ToggleRow extends Row {
        private final BooleanSupplier get;

        ToggleRow(String key, BooleanSupplier get, Consumer<Boolean> set) {
            super(key);
            this.get = get;
            Button b = Button.builder(Component.empty(), x -> set.accept(!get.getAsBoolean()))
                    .bounds(0, 0, 34, 16).build();
            b.setAlpha(0f);
            widget = b;
            tip(b);
        }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            tm.toggle(g, widget.getX() + 5, widget.getY() + 2, get.getAsBoolean());
        }
    }

    private final class SliderRow extends Row {
        private final OSlider slider;
        private final IntFunction<String> fmt;

        SliderRow(String key, int min, int max, int step, IntSupplier get, IntConsumer set, IntFunction<String> fmt) {
            super(key);
            this.fmt = fmt;
            slider = new OSlider(0, 0, 96, 16, min, max, step, get.getAsInt(), set);
            slider.setAlpha(0f);
            widget = slider;
            tip(slider);
        }

        @Override
        int controlSpace() { return widget.getWidth() + 64; }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            int x = widget.getX(), y = widget.getY();
            String v = fmt.apply(slider.current());
            g.drawString(font, v, x - 8 - font.width(v), y + 4, t.accent());
            tm.slider(g, x, y + 3, widget.getWidth(), slider.fraction());
        }
    }

    private final class CycleRow extends Row {
        private final IntSupplier get;
        private final List<String> names;

        CycleRow(String key, List<String> names, IntSupplier get, IntConsumer set) {
            super(key);
            this.get = get;
            this.names = names;
            Button b = Button.builder(Component.empty(), x -> set.accept((get.getAsInt() + 1) % names.size()))
                    .bounds(0, 0, 104, 16).build();
            b.setAlpha(0f);
            widget = b;
            tip(b);
        }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            boxed(g, t, tm, widget, I18n.get(names.get(Mth.clamp(get.getAsInt(), 0, names.size() - 1))));
        }
    }

    private final class ButtonRow extends Row {
        private final String textKey;

        ButtonRow(String key, String textKey, Runnable action) {
            super(key);
            this.textKey = textKey;
            Button b = Button.builder(Component.empty(), x -> action.run()).bounds(0, 0, 104, 16).build();
            b.setAlpha(0f);
            widget = b;
            tip(b);
        }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            boxed(g, t, tm, widget, I18n.get(textKey));
        }
    }

    private final class LinkRow extends Row {
        private final String url;

        LinkRow(String key, String url) {
            super(key);
            this.url = url;
            Button b = Button.builder(Component.empty(), x -> {
                if (minecraft != null) minecraft.keyboardHandler.setClipboard(url);
                notice(I18n.get("orityclient.ui.copied", url));
            }).bounds(0, 0, 104, 16).build();
            b.setAlpha(0f);
            widget = b;
        }

        @Override
        String desc() { return url; }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            boxed(g, t, tm, widget, I18n.get("orityclient.ui.copy"));
        }
    }

    private final class ThemeRow extends Row {
        private final OrityTheme theme;

        ThemeRow(OrityTheme theme) {
            super("theme_" + theme.id());
            this.theme = theme;
            Button b = Button.builder(Component.empty(), x -> {
                OrityThemeManager.get().setById(theme.id());
                OrityConfig.get().theme = theme.id();
                OrityConfig.save();
            }).bounds(0, 0, 80, 16).build();
            b.setAlpha(0f);
            widget = b;
        }

        @Override
        String label() { return I18n.get(theme.translationKey()); }

        @Override
        int controlSpace() { return widget.getWidth() + 44; }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) {
            int x = widget.getX(), y = widget.getY();
            g.fill(x - 40, y + 1, x - 24, y + 15, theme.background());
            g.fill(x - 22, y + 1, x - 8, y + 15, theme.accent());
            boolean current = OrityThemeManager.get().current() == theme;
            boxed(g, t, tm, widget, I18n.get(current ? "orityclient.ui.selected" : "orityclient.ui.select"));
        }
    }

    private final class InfoRow extends Row {
        private final String text;

        InfoRow(String key, String text) {
            super(key == null ? "info" : key);
            this.text = text;
            this.muted = true;
        }

        @Override
        String label() { return text; }

        @Override
        void draw(GuiGraphics g, OrityTheme t, OrityThemeManager tm) { }
    }

    private void boxed(GuiGraphics g, OrityTheme t, OrityThemeManager tm, AbstractWidget w, String text) {
        if (w.isHoveredOrFocused()) tm.panelHover(g, w.getX(), w.getY(), w.getWidth(), w.getHeight());
        else tm.panel(g, w.getX(), w.getY(), w.getWidth(), w.getHeight());
        String s = font.plainSubstrByWidth(text, w.getWidth() - 6);
        g.drawString(font, s, w.getX() + (w.getWidth() - font.width(s)) / 2, w.getY() + 4,
                w.isHoveredOrFocused() ? t.accent() : t.text());
    }

    /** Vanilla slider logic with integer steps; the look is painted by SliderRow. */
    private static final class OSlider extends AbstractSliderButton {
        private final int min, max, step;
        private final IntConsumer set;

        OSlider(int x, int y, int w, int h, int min, int max, int step, int cur, IntConsumer set) {
            super(x, y, w, h, Component.empty(), (Mth.clamp(cur, min, max) - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.step = step;
            this.set = set;
        }

        int current() {
            int steps = Math.round((float) (value * (max - min) / step));
            return Mth.clamp(min + steps * step, min, max);
        }

        double fraction() { return (current() - min) / (double) (max - min); }

        @Override
        protected void updateMessage() { setMessage(Component.empty()); }

        @Override
        protected void applyValue() { set.accept(current()); }
    }
}
