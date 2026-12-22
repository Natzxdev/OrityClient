/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.performance;

import com.natzxdev.orityclient.OrityClient;
import com.natzxdev.orityclient.config.OrityConfig;
import com.natzxdev.orityclient.render.RenderBackendManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

/**
 * Presets, hardware detection, Dynamic FPS and Adaptive Render Distance.
 * Only vanilla options are touched. No OpenGL calls are replaced, so it behaves the same on desktop OpenGL
 * and on translation layers such as MobileGlues, Krypton Wrapper, gl4es, Zink or ANGLE.
 */
public final class PerformanceManager {
    public enum Preset {
        POTATO("potato", 6, 5, ParticleStatus.MINIMAL, 0, 0.5, 0),
        BALANCED("balanced", 12, 8, ParticleStatus.DECREASED, 2, 1.0, 2),
        EXTREME_FPS("extreme", 10, 6, ParticleStatus.DECREASED, 1, 0.75, 1),
        SHADER_READY("shader", 12, 8, ParticleStatus.DECREASED, 3, 1.0, 3);

        public final String cli;
        final int renderDistance, simulationDistance, biomeBlend, mipmaps;
        final ParticleStatus particles;
        final double entityDistance;

        Preset(String cli, int rd, int sd, ParticleStatus particles, int blend, double entity, int mips) {
            this.cli = cli;
            this.renderDistance = rd;
            this.simulationDistance = sd;
            this.particles = particles;
            this.biomeBlend = blend;
            this.entityDistance = entity;
            this.mipmaps = mips;
        }
    }

    private static final PerformanceManager INSTANCE = new PerformanceManager();
    public static PerformanceManager get() { return INSTANCE; }

    private static final int ADAPTIVE_INTERVAL_TICKS = 200;   // every 10 seconds
    private static final int ADAPTIVE_MIN_RD = 4;

    private boolean throttled;
    private int savedFpsLimit;
    private int adaptiveTicks;
    private String rendererLabel;

    /** Applies a preset to the vanilla video options and saves them. */
    public void apply(Minecraft mc, Preset p) {
        Options o = mc.options;
        if (o == null) return;
        o.renderDistance().set(p.renderDistance);
        o.simulationDistance().set(p.simulationDistance);
        o.particles().set(p.particles);
        o.biomeBlendRadius().set(p.biomeBlend);
        o.entityDistanceScaling().set(p.entityDistance);
        o.mipmapLevels().set(p.mipmaps);
        o.save();
        OrityClient.LOGGER.info("Applied preset {}", p);
    }

    /** Picks a preset from RAM, CPU cores, GPU name and whether a shader pack is running. */
    public Preset detect() {
        int cpus = Runtime.getRuntime().availableProcessors();
        long heapMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        String gpu = rawGpu().toLowerCase(Locale.ROOT);
        boolean android = System.getProperty("os.version", "").toLowerCase(Locale.ROOT).contains("android");
        boolean mobileGpu = gpu.contains("adreno") || gpu.contains("mali") || gpu.contains("powervr")
                || gpu.contains("mobileglues") || gpu.contains("krypton") || gpu.contains("gl4es")
                || gpu.contains("angle") || gpu.contains("zink");

        if (android || mobileGpu || heapMb < 2048 || cpus <= 4) return Preset.POTATO;
        if (RenderBackendManager.get().isShaderPackActive()) return Preset.SHADER_READY;
        if (heapMb >= 6144 && cpus >= 8) return Preset.EXTREME_FPS;
        return Preset.BALANCED;
    }

    private static String rawGpu() {
        try {
            String s = GL11.glGetString(GL11.GL_RENDERER);
            return s == null ? "" : s;
        } catch (RuntimeException | Error e) {
            return "";
        }
    }

    /** Short name of the active GL renderer, read once (must be called on the render thread). */
    public String rendererLabel() {
        if (rendererLabel == null) {
            String raw = rawGpu();
            String g = raw.toLowerCase(Locale.ROOT);
            if (g.contains("mobileglues")) rendererLabel = "MobileGlues";
            else if (g.contains("krypton")) rendererLabel = "Krypton Wrapper";
            else if (g.contains("gl4es")) rendererLabel = "gl4es";
            else if (g.contains("zink")) rendererLabel = "Zink";
            else if (g.contains("angle")) rendererLabel = "ANGLE";
            else if (raw.isEmpty()) rendererLabel = "OpenGL";
            else rendererLabel = raw.length() > 24 ? raw.substring(0, 24) : raw;
        }
        return rendererLabel;
    }

    /** Called every client tick. */
    public void tick(Minecraft mc) {
        if (mc.options == null) return;
        tickDynamicFps(mc);
        tickAdaptive(mc);
    }

    /** Dynamic FPS: lowers the frame limit while the window is not focused. */
    private void tickDynamicFps(Minecraft mc) {
        boolean wantThrottle = OrityConfig.get().dynamicFps && !mc.isWindowActive();
        if (wantThrottle && !throttled) {
            savedFpsLimit = mc.options.framerateLimit().get();
            mc.options.framerateLimit().set(Math.max(10, OrityConfig.get().dynamicFpsLimit));
            throttled = true;
        } else if (!wantThrottle && throttled) {
            restore(mc);
        }
    }

    /** Adaptive render distance: steps the distance down when FPS is below target and back up when it recovers. */
    private void tickAdaptive(Minecraft mc) {
        OrityConfig c = OrityConfig.get();
        if (!c.adaptiveRd || mc.level == null || mc.screen != null || !mc.isWindowActive()) {
            adaptiveTicks = 0;
            return;
        }
        if (++adaptiveTicks < ADAPTIVE_INTERVAL_TICKS) return;
        adaptiveTicks = 0;

        int fps = FrameCounter.fps();
        if (fps <= 0) return;
        int rd = mc.options.renderDistance().get();
        int max = Math.max(ADAPTIVE_MIN_RD, c.adaptiveMaxRd);
        int target = Math.max(10, c.adaptiveTargetFps);

        if (fps < target && rd > ADAPTIVE_MIN_RD) {
            int step = fps < target * 0.6 ? 2 : 1;
            mc.options.renderDistance().set(Math.max(ADAPTIVE_MIN_RD, rd - step));
        } else if (fps > target * 1.6 && rd < max) {
            mc.options.renderDistance().set(rd + 1);
        }
    }

    /** Puts the original frame limit back. Also runs on shutdown so the throttled value is never saved. */
    public void restore(Minecraft mc) {
        if (throttled && mc.options != null) {
            mc.options.framerateLimit().set(savedFpsLimit);
        }
        throttled = false;
    }
}
