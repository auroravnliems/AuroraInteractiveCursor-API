plugins {
    `java-library`
    `maven-publish`
}

// JitPack re-publishes this under  com.github.<user>:AuroraInteractiveCursor-API:<tag>
// so the groupId below is only used for a local/manual publish.
group = "com.aurora.interactivecursor"
version = "1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    // ship sources + javadoc so consumers get inline docs & navigation
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Only needed to compile the interface (it references org.bukkit.entity.TextDisplay).
    // It is NOT bundled — consumers already have a server API on the classpath.
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            artifactId = "AuroraInteractiveCursor-API"
        }
    }
}
