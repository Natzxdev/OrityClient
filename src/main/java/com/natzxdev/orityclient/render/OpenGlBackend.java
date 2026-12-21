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
 * OpenGL path. Targets AZDO: persistent-mapped buffers and multi-draw indirect (GL 4.5 / ARB_multi_draw_indirect).
 * Iris hooks into this path, so shader packs work without a separate Sodium install.
 */
public final class OpenGlBackend implements RenderBackend {
    private boolean multiDrawIndirect;

    @Override public RenderBackendManager.Type type() { return RenderBackendManager.Type.OPENGL; }

    @Override public boolean isSupported() { return true; }

    @Override public void init() {
        GLCapabilities caps = GL.getCapabilities();
        multiDrawIndirect = caps.GL_ARB_multi_draw_indirect || caps.OpenGL43;
        // TODO: build the chunk mesh pipeline (region buffers, indirect command buffer) here.
    }

    @Override public void shutdown() { }

    public boolean supportsMultiDrawIndirect() { return multiDrawIndirect; }
}
