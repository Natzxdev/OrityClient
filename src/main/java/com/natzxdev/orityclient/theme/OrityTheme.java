/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.theme;

/** One color palette. All colors are ARGB ints, ready for GuiGraphics#fill. */
public record OrityTheme(
        String id,
        String translationKey,
        int background,
        int surface,
        int surfaceHover,
        int border,
        int accent,
        int text,
        int textMuted,
        boolean translucent) {
}
