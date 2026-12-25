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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * Decides whether an entity should be skipped by the renderer.
 *  1. Distance: entities beyond the configured distance are not drawn.
 *  2. Occlusion: entities fully hidden behind solid blocks are not drawn. Results are cached for 100 ms
 *     so the line-of-sight checks stay cheap. Glass, leaves and other see-through blocks never hide anything.
 * Close entities (under 12 blocks), glowing entities and anything the player rides are always drawn.
 */
public final class EntityCulling {
    private record Entry(long time, boolean occluded) { }

    private static final Map<Integer, Entry> CACHE = new HashMap<>();
    private static final long TTL_NANOS = 100_000_000L;
    private static final long CLEAN_NANOS = 5_000_000_000L;
    private static long lastClean;

    private EntityCulling() { }

    public static boolean shouldCull(Entity entity, double camX, double camY, double camZ) {
        OrityConfig c = OrityConfig.get();
        if (!c.entityCulling) return false;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) return false;
        if (entity == player || entity == mc.getCameraEntity()) return false;
        if (entity.isCurrentlyGlowing() || entity.isPassengerOfSameVehicle(player)) return false;

        double dx = entity.getX() - camX, dy = entity.getY() - camY, dz = entity.getZ() - camZ;
        double dist2 = dx * dx + dy * dy + dz * dz;
        if (dist2 < 144.0) return false;

        int max = c.entityCullDistance;
        if (max > 0 && dist2 > (double) max * max) return true;
        if (!c.entityOcclusion) return false;
        return occluded(level, player, entity, new Vec3(camX, camY, camZ));
    }

    private static boolean occluded(ClientLevel level, LocalPlayer player, Entity entity, Vec3 from) {
        long now = System.nanoTime();
        Entry cached = CACHE.get(entity.getId());
        if (cached != null && now - cached.time() < TTL_NANOS) return cached.occluded();

        if (now - lastClean > CLEAN_NANOS) {
            CACHE.values().removeIf(e -> now - e.time() > CLEAN_NANOS);
            lastClean = now;
        }

        AABB box = entity.getBoundingBox();
        Vec3 center = box.getCenter();
        boolean visible = visible(level, player, from, center)
                || visible(level, player, from, new Vec3(center.x, box.maxY, center.z))
                || visible(level, player, from, new Vec3(center.x, box.minY + 0.1, center.z));
        CACHE.put(entity.getId(), new Entry(now, !visible));
        return !visible;
    }

    private static boolean visible(ClientLevel level, LocalPlayer player, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS) return true;
        if (hit.getLocation().distanceToSqr(to) < 1.0) return true;       // standing right at the wall
        return !level.getBlockState(hit.getBlockPos()).canOcclude();     // see-through block
    }
}
