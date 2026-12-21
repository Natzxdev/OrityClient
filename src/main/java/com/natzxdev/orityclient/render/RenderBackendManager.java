/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.render;

import com.natzxdev.orityclient.OrityClient;
import com.natzxdev.orityclient.config.OrityConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;

/**
 * Chooses between the Vulkan and OpenGL backends and watches Iris.
 * Rule: shader pack active => OpenGL (Iris only supports it). Shader pack off => restore the user's choice.
 */
public final class RenderBackendManager {
    public enum Type { OPENGL, VULKAN }

    private static final RenderBackendManager INSTANCE = new RenderBackendManager();
    public static RenderBackendManager get() { return INSTANCE; }

    private final Map<Type, RenderBackend> backends = new EnumMap<>(Type.class);
    private final boolean irisPresent = FabricLoader.getInstance().isModLoaded("iris");

    private Type userChoice = Type.OPENGL;
    private RenderBackend active;
    private boolean forcedByShaders;
    private boolean lastShaderState;

    private RenderBackendManager() {
        backends.put(Type.OPENGL, new OpenGlBackend());
        backends.put(Type.VULKAN, new VulkanBackend());
    }

    public void init(String saved) {
        try { userChoice = Type.valueOf(saved); } catch (RuntimeException e) { userChoice = Type.OPENGL; }
        activate(resolve(userChoice));
    }

    /** User picked a backend in the settings screen. */
    public void request(Type type) {
        userChoice = type;
        OrityConfig.get().backend = type.name();
        OrityConfig.save();
        if (!forcedByShaders) activate(resolve(type));
        // A real switch of the graphics API needs a renderer restart; ask for one where required.
    }

    public void tick(Minecraft mc) {
        boolean shaders = isShaderPackActive();
        if (shaders == lastShaderState) return;
        lastShaderState = shaders;

        if (shaders && active.type() != Type.OPENGL) {
            forcedByShaders = true;
            activate(backends.get(Type.OPENGL));
            toast(mc, Component.translatable("orityclient.backend.forced_opengl"));
        } else if (!shaders && forcedByShaders) {
            forcedByShaders = false;
            activate(resolve(userChoice));
            toast(mc, Component.translatable("orityclient.backend.restored",
                    Component.translatable("orityclient.backend." + active.type().name().toLowerCase())));
        }
    }

    private RenderBackend resolve(Type wanted) {
        RenderBackend b = backends.get(wanted);
        return b.isSupported() ? b : backends.get(Type.OPENGL);
    }

    private void activate(RenderBackend next) {
        if (active == next) return;
        if (active != null) active.shutdown();
        active = next;
        active.init();
        OrityClient.LOGGER.info("Render backend: {}", active.type());
    }

    public RenderBackend active() { return active; }
    public boolean isIrisPresent() { return irisPresent; }

    /** Iris is optional, so it is reached by reflection and never linked at compile time. */
    public boolean isShaderPackActive() {
        if (!irisPresent) return false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            Method m = api.getMethod("isShaderPackInUse");
            return (boolean) m.invoke(inst);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static void toast(Minecraft mc, Component text) {
        if (mc.player != null) mc.player.displayClientMessage(text, true);
    }
}
