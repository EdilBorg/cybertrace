package com.cybertrace.persistence;

import org.flywaydb.core.Flyway;

import javax.sql.DataSource;

public class FlywayConfig {
    public static void migrate(DataSource dataSource) {
        Flyway.configure()
            .dataSource(dataSource)
            .locations("db/migration")
            .baselineOnMigrate(true)
            .validateOnMigrate(true)
            .load()
            .migrate();
    }
}