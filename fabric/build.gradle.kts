plugins {
    id("net.fabricmc.fabric-loom")
}
dependencies {
    include(implementation(project(":common"))!!)

    val minecraftVersion = libs.versions.minecraft.get()
    minecraft("com.mojang", "minecraft", minecraftVersion)
    val fabricLoaderVersion = libs.versions.fabricLoader.get()
    implementation("net.fabricmc", "fabric-loader", fabricLoaderVersion)

    val fabricVersion = libs.versions.fabric.get()
    runtimeOnly("net.fabricmc.fabric-api", "fabric-api", fabricVersion)
    implementation(fabricApi.module("fabric-lifecycle-events-v1", fabricVersion))
    implementation(fabricApi.module("fabric-message-api-v1", fabricVersion))
    implementation(fabricApi.module("fabric-networking-api-v1", fabricVersion))
    implementation(fabricApi.module("fabric-rendering-v1", fabricVersion))
    val fabricKotlinVersion = libs.versions.fabricKotlin.get()
    implementation("net.fabricmc", "fabric-language-kotlin", fabricKotlinVersion)

    val adventurePlatformFabricVersion = libs.versions.adventurePlatformFabric.get()
    include(implementation("net.kyori:adventure-platform-mod-shared-fabric-repack:$adventurePlatformFabricVersion")!!)
    val cloudMinecraftModdedVersion = libs.versions.cloudMinecraftModded.get()
    include(implementation("org.incendo:cloud-fabric:$cloudMinecraftModdedVersion")!!)
}
tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("fabric.mod.json") { expand(mapOf("version" to project.version)) }
    }
}
