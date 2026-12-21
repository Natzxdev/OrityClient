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
import com.natzxdev.orityclient.fullbright.FullbrightManager;
import com.natzxdev.orityclient.render.RenderBackendManager;
import com.natzxdev.orityclient.theme.OrityThemeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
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

    @Override
    public void onInitializeClient() {
        OrityConfig.load();
        OrityThemeManager.get().setById(OrityConfig.get().theme);
        RenderBackendManager.get().init(OrityConfig.get().backend);

        // Since 1.21.9 a key category is an object instead of a String; Stonecutter picks the right one.
        //? if >=1.21.9 {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"));
        *///?} else {
        String category = "key.categories.orityclient";
        //?}
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.orityclient.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        LOGGER.info("OrityClient by Natzxdev - https://github.com/Natzxdev/OrityClient");
    }

    private void onTick(Minecraft mc) {
        while (fullbrightKey.consumeClick()) {
            FullbrightManager.get().toggle(mc);
        }
        RenderBackendManager.get().tick(mc);
        FullbrightManager.get().tick(mc);
    }
}
