package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.port.ProviderRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProviderRepository implements ProviderRepository {
    private final DataSource dataSource;

    public SqliteProviderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO provider_configs (provider_id, enabled, api_key_encrypted, default_scanners, quota_limit, quota_window_seconds, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE provider_configs SET enabled = ?, api_key_encrypted = ?, default_scanners = ?, quota_limit = ?, quota_window_seconds = ?, updated_at = ? WHERE provider_id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM provider_configs WHERE provider_id = ?";
    private static final String SELECT_ALL = "SELECT * FROM provider_configs ORDER BY provider_id";
    private static final String SELECT_ENABLED = "SELECT * FROM provider_configs WHERE enabled = 1 ORDER BY provider_id";
    private static final String DELETE_BY_ID = "DELETE FROM provider_configs WHERE provider_id = ?";

    @Override
    public ProviderConfig save(ProviderConfig config) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM provider_configs WHERE provider_id = ?")) {
                checkPs.setString(1, config.providerId());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            ps.setInt(1, config.enabled() ? 1 : 0);
                            ps.setString(2, config.apiKeyEncrypted());
                            ps.setString(3, String.join(",", config.defaultScanners()));
                            ps.setInt(4, config.quotaLimit());
                            ps.setInt(5, config.quotaWindowSeconds());
                            ps.setLong(6, System.currentTimeMillis());
                            ps.setString(7, config.providerId());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            ps.setString(1, config.providerId());
                            ps.setInt(2, config.enabled() ? 1 : 0);
                            ps.setString(3, config.apiKeyEncrypted());
                            ps.setString(4, String.join(",", config.defaultScanners()));
                            ps.setInt(5, config.quotaLimit());
                            ps.setInt(6, config.quotaWindowSeconds());
                            ps.setLong(7, System.currentTimeMillis());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return config;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save provider config failed", e);
        }
    }

    @Override
    public Optional<ProviderConfig> findById(String providerId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, providerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find provider by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ProviderConfig> findAll() {
        List<ProviderConfig> configs = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) configs.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all providers failed", e);
        }
        return configs;
    }

    @Override
    public List<ProviderConfig> findEnabled() {
        List<ProviderConfig> configs = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ENABLED);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) configs.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find enabled providers failed", e);
        }
        return configs;
    }

    @Override
    public void deleteById(String providerId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID)) {
            ps.setString(1, providerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete provider failed", e);
        }
    }

    private ProviderConfig mapRow(ResultSet rs) throws SQLException {
        String scannersStr = rs.getString("default_scanners");
        java.util.List<String> scanners = scannersStr == null || scannersStr.isEmpty() ? java.util.List.of() :
            java.util.Arrays.asList(scannersStr.split(","));
        return new ProviderConfig(
            rs.getString("provider_id"),
            rs.getInt("enabled") == 1,
            rs.getString("api_key_encrypted"),
            scanners,
            rs.getInt("quota_limit"),
            rs.getInt("quota_window_seconds")
        );
    }
}