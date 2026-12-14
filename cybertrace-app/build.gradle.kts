plugins {
    id("application")
    id("com.github.johnrengelman.shadow")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(project(":cybertrace-core"))
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-integration"))
    implementation(project(":cybertrace-persistence"))
    implementation(project(":cybertrace-reporting"))
    implementation(project(":cybertrace-security"))
    implementation(project(":cybertrace-ui"))

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-junit-jupiter:5.11.0")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}

application {
    mainClass.set("com.cybertrace.app.CyberTraceApplication")
}

tasks.shadowJar {
    archiveClassifier.set("")
    manifest {
        attributes("Main-Class" to "com.cybertrace.app.CyberTraceApplication")
    }
    mergeServiceFiles()
}

tasks.withType<Test> {
    useJUnitPlatform()
    systemProperty("java.awt.headless", "true")
}

tasks.named<JavaCompile>("compileJava") {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation", "-parameters"))
}