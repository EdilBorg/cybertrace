plugins {
    id("application")
    id("com.github.johnrengelman.shadow")
}

dependencies {
    implementation(project(":cybertrace-core"))
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-integration"))
    implementation(project(":cybertrace-persistence"))
    implementation(project(":cybertrace-reporting"))
    implementation(project(":cybertrace-security"))
    implementation(project(":cybertrace-ui"))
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