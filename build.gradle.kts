plugins {
    id("java")
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.etsuya.intellij.mavenrightclicksetter"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

intellij {
    version.set("2023.1")
    type.set("IC")
    plugins.set(listOf("org.jetbrains.idea.maven"))
}

tasks {
    patchPluginXml {
        sinceBuild.set("231")
        untilBuild.set("")
    }

    processResources {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN") ?: "")
        privateKey.set(System.getenv("PRIVATE_KEY") ?: "")
        password.set(System.getenv("PRIVATE_KEY_PASSWORD") ?: "")
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN") ?: "")
    }
}
