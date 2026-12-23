version = "1.0.0-SNAPSHOT"

plugins {
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

repositories {
    mavenLocal()
}

dependencies {
    compileOnly(project(":kiterino-api"))
    paperweight.paperDevBundle("26.4.1.local-SNAPSHOT", "me.sosedik.kiterino")
}

tasks.processResources {
    val apiVersion = rootProject.providers.gradleProperty("mcVersion").get()
    val props = mapOf(
        "version" to project.version,
        "apiversion" to "\"$apiVersion\"",
    )
    inputs.properties(props)
    filesMatching("paper-plugin.yml") {
        expand(props)
    }
}
