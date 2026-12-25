/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.util;

import net.minecraft.client.OptionInstance;
import net.minecraft.util.Mth;

/**
 * Reads and writes enum options by position, so no enum class has to be imported.
 * ParticleStatus moved to another package in 1.21.2, which broke a direct import.
 */
public final class OptionUtil {
    private OptionUtil() { }

    public static <E extends Enum<E>> int ordinal(OptionInstance<E> option) {
        return option.get().ordinal();
    }

    public static <E extends Enum<E>> void setOrdinal(OptionInstance<E> option, int ordinal) {
        E[] values = option.get().getDeclaringClass().getEnumConstants();
        option.set(values[Mth.clamp(ordinal, 0, values.length - 1)]);
    }
}
