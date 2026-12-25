/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.natzxdev.orityclient.OrityClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Small JSON config stored in config/orityclient.json. */
public final class OrityConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("orityclient.json");
    private static OrityConfig instance = new OrityConfig();

    public String backend = "OPENGL";
    public String theme = "midnight";
    public boolean fullbright = false;
    public String fullbrightMode = "VANILLA";
    public int fullbrightIntensity = 100;
    public boolean dynamicFps = true;
    public int dynamicFpsLimit = 15;
    public boolean adaptiveRd = false;
    public int adaptiveTargetFps = 40;
    public int adaptiveMaxRd = 12;
    public boolean freeMemory = false;
    public boolean autoPickup = false;
    public boolean entityCulling = true;
    public boolean entityOcclusion = true;
    public int entityCullDistance = 128;
    public boolean particleCulling = true;
    public int particleDistance = 48;
    public boolean smoothChunks = true;
    public boolean fullbrightAuto = true;

    public static OrityConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                instance = GSON.fromJson(Files.readString(FILE), OrityConfig.class);
                if (instance == null) instance = new OrityConfig();
            }
        } catch (IOException | RuntimeException e) {
            OrityClient.LOGGER.warn("Could not read config, using defaults", e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            OrityClient.LOGGER.warn("Could not save config", e);
        }
    }
}
