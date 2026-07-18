plugins {
    id("net.kyori.blossom")
}
repositories {
    maven("https://libraries.minecraft.net")
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc-repo"
    }
}
dependencies {
    compileOnly("com.mojang:brigadier:1.0.18")

    compileOnly("com.google.code.gson:gson:2.13.2")

    val adventureVersion = libs.versions.adventure.get()
    compileOnly("net.kyori:adventure-api:$adventureVersion")
    compileOnly("net.kyori:adventure-text-serializer-gson:$adventureVersion")

    compileOnly("org.slf4j:slf4j-api:2.0.17")
    compileOnly("org.apache.logging.log4j:log4j-api:2.25.0")

    implementation("org.jsoup:jsoup:1.21.2")
    implementation("com.electronwill.night-config:toml:3.6.7")

    val nettyVersion = libs.versions.netty.get()
    compileOnly("io.netty:netty-buffer:$nettyVersion")

    api(fileTree(mapOf("dir" to "lib", "include" to listOf("*.jar"))))
}
sourceSets {
    main {
        blossom {
            kotlinSources {
                property("version", version.toString())
            }
        }
    }
}
