plugins {
    id("fabric-loom") version "1.6.1"
    id("java")
}

group = "com.claudelink"
version = "1.0.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.1")
    mappings("net.fabricmc:yarn:1.21.1+build.1:v2")
    modImplementation("net.fabricmc:fabric-loader:0.16.14")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.119.0+1.21.1")

    // JSON parsing for MCP protocol
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    implementation("com.fasterxml.jackson.core:jackson-core:2.17.2")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.17.2")
}

loom {
    mappingsLayer("yarn")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs << "-Xlint:unchecked" << "-Xlint:deprecation"
}

tasks.named("jar") {
    manifest {
        attributes(
            "Main-Class" to "com.claudelink.ClaudelinkMod",
            "Fabric-Mod" to "true"
        )
    }
    from(configurations.runtimeClasspath.get().map {
        if (it.isDirectory)
            zipTree(it)
        else
            it
    }) {
        exclude("META-INF/*.RSA", "META-INF/*.SF", "META-INF/*.DSA")
    }
}