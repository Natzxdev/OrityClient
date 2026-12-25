/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.feature;

import com.natzxdev.orityclient.config.OrityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;

/** Skips particles that appear farther from the camera than the configured distance. */
public final class ParticleCulling {
    private ParticleCulling() { }

    public static boolean shouldCull(Particle particle) {
        OrityConfig c = OrityConfig.get();
        if (!c.particleCulling) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gameRenderer == null) return false;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Vec3 pos = particle.getBoundingBox().getCenter();
        double max = c.particleDistance;
        return pos.distanceToSqr(cam) > max * max;
    }
}
