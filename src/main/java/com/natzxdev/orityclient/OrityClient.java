/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient;

import com.mojang.blaze3d.platform.InputConstants;
import com.natzxdev.orityclient.config.OrityConfig;
import com.natzxdev.orityclient.feature.AutoPickup;
import com.natzxdev.orityclient.fullbright.FullbrightManager;
import com.natzxdev.orityclient.performance.FrameCounter;
import com.natzxdev.orityclient.performance.PerformanceManager;
import com.natzxdev.orityclient.render.RenderBackendManager;
import com.natzxdev.orityclient.screen.OrityScreen;
import com.natzxdev.orityclient.theme.OrityThemeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OrityClient implements ClientModInitializer {
    public static final String MOD_ID = "orityclient";
    public static final String REPO_URL = "https://github.com/Natzxdev/OrityClient";
    public static final String AUTHOR_URL = "https://github.com/Natzxdev";
    public static final String DONATE_URL = "https://sociabuzz.com/natzxdev/tribe";
    public static final Logger LOGGER = LoggerFactory.getLogger("OrityClient");

    private static KeyMapping fullbrightKey;
    private static KeyMapping settingsKey;

    @Override
    public void onInitializeClient() {
        OrityConfig.load();
        OrityThemeManager.get().setById(OrityConfig.get().theme);
        FullbrightManager.get().reloadFromConfig();
        RenderBackendManager.get().init(OrityConfig.get().backend);

        // Key categories became objects in 1.21.9, and ResourceLocation was renamed to Identifier in 1.21.11.
        // Stonecutter keeps the right branch for each Minecraft version (1.21.9 and 1.21.10 are not built).
        //? if >=1.21.11 {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        *///?} else {
        String category = "key.categories.orityclient";
        //?}
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.orityclient.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));
        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.orityclient.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        AutoPickup.register();
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> FrameCounter.onFrame());
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(PerformanceManager.get()::restore);

        // A button on the title and pause screens, so touch users do not need a keyboard shortcut.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("OrityClient"),
                        b -> client.setScreen(new OrityScreen(screen))).bounds(6, 6, 100, 20).build());
            }
            if (screen instanceof PauseScreen && OrityConfig.get().freeMemory) {
                System.gc();
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (OrityConfig.get().freeMemory) System.gc();
        });

        LOGGER.info("OrityClient by Natzxdev - https://github.com/Natzxdev/OrityClient");
    }

    private void onTick(Minecraft mc) {
        while (fullbrightKey.consumeClick()) {
            FullbrightManager.get().toggle(mc);
        }
        while (settingsKey.consumeClick()) {
            mc.setScreen(new OrityScreen(mc.screen));
        }
        RenderBackendManager.get().tick(mc);
        FullbrightManager.get().tick(mc);
        PerformanceManager.get().tick(mc);
    }
}
