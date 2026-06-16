plugins {
    id("net.fabricmc.fabric-loom")
}
dependencies {
    include(implementation(project(":common"))!!)

    val minecraftVersion: String by project
    minecraft("com.mojang", "minecraft", minecraftVersion)
    val fabricLoaderVersion: String by project
    implementation("net.fabricmc", "fabric-loader", fabricLoaderVersion)

    val fabricVersion: String by project
    runtimeOnly("net.fabricmc.fabric-api", "fabric-api", fabricVersion)
    implementation(fabricApi.module("fabric-lifecycle-events-v1", fabricVersion))
    implementation(fabricApi.module("fabric-message-api-v1", fabricVersion))
    implementation(fabricApi.module("fabric-networking-api-v1", fabricVersion))
    implementation(fabricApi.module("fabric-rendering-v1", fabricVersion))
    val fabricKotlinVersion: String by project
    implementation("net.fabricmc", "fabric-language-kotlin", fabricKotlinVersion)

    val adventurePlatformFabricVersion: String by project
    include(implementation("net.kyori:adventure-platform-mod-shared-fabric-repack:$adventurePlatformFabricVersion")!!)
    val cloudMinecraftModdedVersion: String by project
    include(implementation("org.incendo:cloud-fabric:$cloudMinecraftModdedVersion")!!)
}
tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("fabric.mod.json") { expand(mapOf("version" to project.version)) }
    }
}
