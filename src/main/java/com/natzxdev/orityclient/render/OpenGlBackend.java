/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.render;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

/**
 * OpenGL path. It does not replace any GL call, so it works the same on desktop OpenGL and on
 * translation layers such as MobileGlues, Krypton Wrapper, gl4es, Zink and ANGLE.
 * init() must not touch GL: the mod entrypoint runs before the game creates its GL context.
 */
public final class OpenGlBackend implements RenderBackend {
    private Boolean multiDrawIndirect;

    @Override public RenderBackendManager.Type type() { return RenderBackendManager.Type.OPENGL; }

    @Override public boolean isSupported() { return true; }

    @Override public void init() { }

    @Override public void shutdown() { }

    /** Only call this once rendering has started. Returns false when no GL context is current. */
    public boolean supportsMultiDrawIndirect() {
        if (multiDrawIndirect == null) {
            try {
                GLCapabilities caps = GL.getCapabilities();
                multiDrawIndirect = caps.GL_ARB_multi_draw_indirect || caps.OpenGL43;
            } catch (IllegalStateException e) {
                return false;
            }
        }
        return multiDrawIndirect;
    }
}
