/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.feature;

import com.natzxdev.orityclient.config.OrityConfig;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * Auto pickup: block drops go straight into the inventory.
 * Drops are decided by the server, so this only works where the game runs its own server
 * (singleplayer and LAN host). On a remote server nothing happens and nothing breaks.
 */
public final class AutoPickup {
    private AutoPickup() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!OrityConfig.get().autoPickup) return;
            if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer sp)) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !mc.player.getUUID().equals(sp.getUUID())) return;

            for (ItemEntity drop : serverLevel.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.5))) {
                if (drop.tickCount > 5) continue;           // only the drops that were just created
                ItemStack stack = drop.getItem();
                if (sp.getInventory().add(stack) || stack.isEmpty()) {
                    drop.discard();
                }
            }
        });
    }
}
