import io.papermc.paperweight.checkstyle.PaperCheckstyleExt
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    id("io.papermc.paperweight.patcher") version "2.0.0-beta.24"
}

paperweight {
    upstreams.register("purpur") {
        repo = github("PurpurMC", "Purpur")
        ref = providers.gradleProperty("purpurCommit")

        patchFile {
            path = "purpur-server/build.gradle.kts"
            outputFile = file("kiterino-server/build.gradle.kts")
            patchFile = file("kiterino-server/build.gradle.kts.patch")
        }
        patchFile {
            path = "purpur-api/build.gradle.kts"
            outputFile = file("kiterino-api/build.gradle.kts")
            patchFile = file("kiterino-api/build.gradle.kts.patch")
        }
        patchFile {
            path = "purpur-checkstyle/build.gradle.kts"
            outputFile = file("kiterino-checkstyle/build.gradle.kts")
            patchFile = file("kiterino-checkstyle/build.gradle.kts.patch")
        }
        patchRepo("paperApi") {
            upstreamPath = "paper-api"
            patchesDir = file("kiterino-api/paper-patches")
            outputDir = file("paper-api")
        }
        patchDir("purpurApi") {
            upstreamPath = "purpur-api"
            excludes = listOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches")
            patchesDir = file("kiterino-api/purpur-patches")
            outputDir = file("purpur-api")
        }
        patchRepo("paperCheckstyle") {
            upstreamPath = "paper-checkstyle"
            patchesDir = file("kiterino-checkstyle/paper-patches")
            outputDir = file("paper-checkstyle")
        }
        patchRepo("purpurCheckstyleConfig") {
            upstreamPath = ".checkstyle"
            patchesDir = file("kiterino-checkstyle/config-patches")
            outputDir = file(".checkstyle")
        }
    }
}

val paperMavenPublicUrl = "https://repo.papermc.io/repository/maven-public/"

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    repositories {
        mavenCentral()
        maven(paperMavenPublicUrl)
    }

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    val checkstyleDisabled = setOf("kiterino-server", "test-plugin")

    if (name !in checkstyleDisabled) {
        apply(plugin = "io.papermc.paperweight.paper-checkstyle")
        extensions.configure<PaperCheckstyleExt> {
            typeUseAnnotationsFile.set(rootProject.layout.projectDirectory.file(".checkstyle/type_use_annotations.txt"))
        }

        dependencies {
            "checkstyle"(project(":kiterino-checkstyle"))
        }
    } else {
        // Paper's server build script applies the plugin by itself, only check Kiterino's own files
        tasks.withType<Checkstyle>().configureEach {
            include("me/sosedik/**")
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = Charsets.UTF_8.name()
        options.release = 25
        options.isFork = true
        options.compilerArgs.addAll(listOf("-Xlint:-deprecation", "-Xlint:-removal"))
    }
    tasks.withType<Javadoc> {
        options.encoding = Charsets.UTF_8.name()
    }
    tasks.withType<ProcessResources> {
        filteringCharset = Charsets.UTF_8.name()
    }
    tasks.withType<Test> {
        testLogging {
            showStackTraces = true
            exceptionFormat = TestExceptionFormat.FULL
            events(TestLogEvent.STANDARD_OUT)
        }
    }
    tasks.withType<AbstractArchiveTask>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
}

tasks.register("printMinecraftVersion") {
    description = "Prints Minecraft version"
    doLast {
        println(providers.gradleProperty("mcVersion").get().trim())
    }
}

tasks.register("printKiterinoVersion") {
    description = "Prints Kiterino version"
    doLast {
        println(project.version)
    }
}
