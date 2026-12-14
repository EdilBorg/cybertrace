plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
    id("org.flywaydb.flyway") version "10.15.0" apply false
}

subprojects {
    group = "com.cybertrace"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation", "-parameters"))
    }
}