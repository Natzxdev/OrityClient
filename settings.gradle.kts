/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases")
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.7"
}

stonecutter {
    create(rootProject) {
        // 1.21.x uses Java 21, the year-based 26.x releases use Java 25.
        versions("1.21.1", "1.21.4", "1.21.8", "1.21.11", "26.1", "26.4.1")
        vcsVersion = "26.4.1"
    }
}

rootProject.name = "OrityClient"
