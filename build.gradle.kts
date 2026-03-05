plugins {
    id("java-library")
    id("org.allaymc.gradle.plugin") version "0.2.1"
}

group = "org.clexagod.netherworldgen"
description = "Custom Nether world generation plugin for Allay."
version = "0.1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    testCompileOnly("org.projectlombok:lombok:1.18.38")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.38")
}

allay {
    api = "0.25.0"

    plugin {
        entrance = ".NetherWorldGenPlugin"
        authors += "ClexaGod"
        website = "https://github.com/ClexaGod/NetherWorldGen"
    }
}
