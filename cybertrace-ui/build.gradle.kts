plugins {
    id("java")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-core"))
    implementation(project(":cybertrace-integration"))
    implementation(project(":cybertrace-persistence"))
    implementation(project(":cybertrace-security"))
    implementation("com.formdev:flatlaf:${project.property("flatlafVersion")}")
    implementation("com.miglayout:miglayout-swing:${project.property("miglayoutVersion")}")
    implementation("org.apache.xmlgraphics:batik-transcoder:${project.property("batikVersion")}")
    implementation("org.apache.xmlgraphics:batik-svggen:${project.property("batikVersion")}")
    implementation("org.apache.xmlgraphics:batik-codec:${project.property("batikVersion")}")

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-junit-jupiter:5.11.0")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}

tasks.withType<Test> {
    useJUnitPlatform()
}