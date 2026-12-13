import org.gradle.internal.extensions.stdlib.capitalized
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.kotlinKapt) apply false
    alias(libs.plugins.blossom) apply false
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.runVelocity) apply false
    alias(libs.plugins.fabricLoom) apply false
    checkstyle
}
allprojects {
    repositories {
        mavenCentral()
    }
}
val ktlint = configurations.create("ktlint")
dependencies {
    ktlint("io.github.ktlint.core:ktlint-cli:2.0.0") {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        }
    }
}
// Use libs on rootProject for subprojects
val Project.libs: org.gradle.accessors.dm.LibrariesForLibs get() = rootProject.extensions.getByName("libs") as org.gradle.accessors.dm.LibrariesForLibs
subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "checkstyle")
    checkstyle {
        toolVersion = libs.versions.checkstyle.get()
        configFile = rootProject.file("checkstyle.xml")
        maxErrors = 0
        maxWarnings = 0
    }
    base {
        archivesName.set("${rootProject.name}-${project.name.capitalized()}")
    }
    version = project.property("modVersion") as String
    group = project.property("mavenGroup") as String
    dependencies {
        compileOnly(libs.kotlin.stdlib)
        compileOnly(libs.kotlin.reflect)

        implementation(libs.cloud.core)
        implementation(libs.cloud.brigadier)
        implementation(libs.cloud.minecraft.extras)
        implementation(libs.cloud.translations.core)
        // implementation(libs.cloud.translations.minecraft.extras)
    }
    val javaVersion = JavaVersion.VERSION_25
    tasks {
        val ktlintCheck = register("ktlintCheck", JavaExec::class) {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Check Kotlin code style."
            classpath = ktlint
            mainClass.set("io.github.ktlint.core.Main")
            args("src/**/*.kt", "**/*.kts", "!**/build/**")
        }
        withType<JavaCompile> {
            dependsOn(ktlintCheck)
            options.encoding = "UTF-8"
            sourceCompatibility = javaVersion.toString()
            targetCompatibility = javaVersion.toString()
            options.release = javaVersion.toString().toInt()
        }
        jar { from("LICENSE") { rename { "${it}_${base.archivesName.get()}" } } }
    }
    java {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
        withSourcesJar()
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }
    }
}
