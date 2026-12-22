/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.performance;

/** Counts rendered frames (fed from the HUD callback) so FPS is known without touching Minecraft internals. */
public final class FrameCounter {
    private static long windowStart = System.nanoTime();
    private static long lastFrame = windowStart;
    private static int frames;
    private static int fps;

    private FrameCounter() { }

    public static void onFrame() {
        long now = System.nanoTime();
        lastFrame = now;
        frames++;
        if (now - windowStart >= 1_000_000_000L) {
            fps = (int) (frames * 1_000_000_000.0 / (now - windowStart));
            frames = 0;
            windowStart = now;
        }
    }

    /** Current FPS, or 0 when no frame was counted recently (for example on the title screen). */
    public static int fps() {
        return System.nanoTime() - lastFrame > 2_000_000_000L ? 0 : fps;
    }
}
