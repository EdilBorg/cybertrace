package com.cybertrace.persistence;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.File;

public class SqliteDatabase implements AutoCloseable {
    private final HikariDataSource dataSource;

    public SqliteDatabase(String dbPath) {
        File dbFile = new File(dbPath).getAbsoluteFile();
        dbFile.getParentFile().mkdirs();

        String url = "jdbc:sqlite:" + dbFile + "?journal_mode=WAL&busy_timeout=5000&foreign_keys=ON";

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setMaximumPoolSize(4);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(5000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(600000);
        config.setAutoCommit(true);
        config.setPoolName("CyberTrace-Pool");

        this.dataSource = new HikariDataSource(config);
    }

    public DataSource dataSource() {
        return dataSource;
    }

    @Override
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}