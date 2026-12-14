plugins {
    id("java")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(project(":cybertrace-core"))
    implementation("com.openhtmltopdf:openhtmltopdf-core:${project.property("openhtmltopdfVersion")}")
    implementation("com.openhtmltopdf:openhtmltopdf-pdfbox:${project.property("openhtmltopdfVersion")}")
    implementation("org.thymeleaf:thymeleaf:${project.property("thymeleafVersion")}")
    implementation("com.fasterxml.jackson.core:jackson-databind:${project.property("jacksonVersion")}")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${project.property("jacksonVersion")}")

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