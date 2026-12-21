/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

package com.natzxdev.orityclient.render;

/** One implementation per graphics API. Both live behind this interface so UI and options stay API-agnostic. */
public interface RenderBackend {
    RenderBackendManager.Type type();

    /** True when this API can run on the current machine (driver, LWJGL natives, GPU features). */
    boolean isSupported();

    void init();

    void shutdown();
}
