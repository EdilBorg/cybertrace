dependencies {
    implementation(project(":cybertrace-application"))
    implementation("org.xerial:sqlite-jdbc:${sqliteJdbcVersion}")
    implementation("org.flywaydb:flyway-core:${flywayVersion}")
    implementation("com.zaxxer:HikariCP:${hikaricpVersion}")
}