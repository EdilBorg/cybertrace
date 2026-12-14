plugins {
    id("java") version "21" apply false
    id("application") apply false
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
    id("org.flywaydb.flyway") version "10.15.0" apply false
    kotlin("jvm") version "1.9.22" apply false
}

subprojects {
    group = "com.cybertrace"
    version = "1.0.0-SNAPSHOT"

    java {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        testImplementation(platform("org.junit:junit-bom:5.10.2"))
        testImplementation("org.junit.jupiter:junit-jupiter")
        testImplementation("org.mockito:mockito-junit-jupiter:5.11.0")
        testImplementation("org.assertj:assertj-core:3.24.2")
        testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
        systemProperty("java.awt.headless", "true")
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll("-Xlint:unchecked", "-Xlint:deprecation", "-parameters")
    }
}