/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.fullbright;

import com.natzxdev.orityclient.config.OrityConfig;
import com.natzxdev.orityclient.render.RenderBackendManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Smart Fullbright.
 *  VANILLA            - overrides the gamma option (see OptionInstanceMixin). Cheapest, but shader packs ignore it.
 *  SHADER_COMPATIBLE  - applies a client-side Night Vision effect, which Iris shader packs honor.
 * With "auto" on, the mode follows whether a shader pack is running.
 */
public final class FullbrightManager {
    public enum Mode { VANILLA, SHADER_COMPATIBLE }

    private static final FullbrightManager INSTANCE = new FullbrightManager();
    public static FullbrightManager get() { return INSTANCE; }

    private static final double MAX_GAMMA = 15.0;
    private static final int LONG = 1_000_000;

    private boolean enabled = OrityConfig.get().fullbright;
    private Mode mode = parse(OrityConfig.get().fullbrightMode);
    private int intensity = clamp(OrityConfig.get().fullbrightIntensity);
    private boolean auto = true;
    private boolean effectApplied;

    /** The singleton can be created before the config file is read, so OrityClient calls this once it is loaded. */
    public void reloadFromConfig() {
        enabled = OrityConfig.get().fullbright;
        mode = parse(OrityConfig.get().fullbrightMode);
        intensity = clamp(OrityConfig.get().fullbrightIntensity);
        auto = OrityConfig.get().fullbrightAuto;
    }

    public void toggle(Minecraft mc) {
        enabled = !enabled;
        OrityConfig.get().fullbright = enabled;
        OrityConfig.save();
        if (!enabled) clearEffect(mc);
        if (mc.player != null) {
            mc.player.displayClientMessage(enabled
                    ? Component.translatable("orityclient.fullbright.on", intensity)
                    : Component.translatable("orityclient.fullbright.off"), true);
        }
    }

    public void tick(Minecraft mc) {
        if (mc.player == null) { effectApplied = false; return; }
        if (!enabled) return;

        Mode effective = auto
                ? (RenderBackendManager.get().isShaderPackActive() ? Mode.SHADER_COMPATIBLE : Mode.VANILLA)
                : mode;

        if (effective == Mode.SHADER_COMPATIBLE) {
            // Re-apply before it runs out. Amplifier 0 only: the effect itself has no strength setting.
            MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < LONG / 2) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, LONG, 0, false, false, false));
                effectApplied = true;
            }
        } else {
            clearEffect(mc);
        }
    }

    private void clearEffect(Minecraft mc) {
        if (effectApplied && mc.player != null) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        effectApplied = false;
    }

    /** Used by OptionInstanceMixin. */
    public boolean usesGammaOverride() {
        if (!enabled) return false;
        if (auto && RenderBackendManager.get().isShaderPackActive()) return false;
        return auto || mode == Mode.VANILLA;
    }

    /** Intensity 0-100 % maps to gamma 0.0-15.0. */
    public double gamma() { return MAX_GAMMA * intensity / 100.0; }

    public boolean isEnabled() { return enabled; }
    public int intensity() { return intensity; }
    public Mode mode() { return mode; }

    public void setIntensity(int pct) {
        intensity = clamp(pct);
        OrityConfig.get().fullbrightIntensity = intensity;
        OrityConfig.save();
    }

    public void setMode(Mode m) {
        mode = m;
        OrityConfig.get().fullbrightMode = m.name();
        OrityConfig.save();
    }

    public void setAuto(boolean a) {
        auto = a;
        OrityConfig.get().fullbrightAuto = a;
        OrityConfig.save();
    }

    public boolean isAuto() { return auto; }

    private static int clamp(int v) { return Math.max(0, Math.min(100, v)); }

    private static Mode parse(String s) {
        try { return Mode.valueOf(s); } catch (RuntimeException e) { return Mode.VANILLA; }
    }
}
