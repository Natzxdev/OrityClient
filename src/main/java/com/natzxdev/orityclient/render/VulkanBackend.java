/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.render;

import org.lwjgl.glfw.GLFWVulkan;

/**
 * Vulkan path (experimental). This is a scaffold: device selection, swapchain, and the chunk
 * pipeline still have to be written. Until then isSupported() reports false unless explicitly enabled.
 */
public final class VulkanBackend implements RenderBackend {
    private static final boolean IMPLEMENTED = false;

    @Override public RenderBackendManager.Type type() { return RenderBackendManager.Type.VULKAN; }

    @Override public boolean isSupported() {
        return IMPLEMENTED && GLFWVulkan.glfwVulkanSupported();
    }

    @Override public void init() {
        // TODO: VkInstance, physical device pick, queues, swapchain, per-thread command pools.
    }

    @Override public void shutdown() { }
}
