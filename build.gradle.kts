/*
 * OrityClient
 * Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
 * Repository: https://github.com/Natzxdev/OrityClient
 * Author profile: https://github.com/Natzxdev
 * Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
 */

plugins {
    id("fabric-loom") version "1.11-SNAPSHOT"
    id("maven-publish")
}

val mc = stonecutter.current.version
val javaVersion = if (stonecutter.eval(mc, ">=26.1")) 25 else 21

version = "${property("mod_version")}+$mc"
group = property("maven_group") as String

base { archivesName.set("orityclient") }

repositories {
    maven("https://maven.terraformersmc.com/")
}

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    // Mojang names are used everywhere. 26.x ships unobfuscated, so no mappings there.
    if (stonecutter.eval(mc, "<26.1")) {
        mappings(loom.officialMojangMappings())
    }
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")
    modCompileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

tasks.processResources {
    val props = mapOf("version" to project.version, "mc" to mc)
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

tasks.jar {
    // The license must ship inside every JAR.
    from("LICENSE")
}
