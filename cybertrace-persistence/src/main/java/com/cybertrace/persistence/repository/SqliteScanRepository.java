package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanTrigger;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteScanRepository implements ScanRepository {
    private final DataSource dataSource;

    public SqliteScanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO scans (id, asset_id, status, started_at, completed_at, providers_requested, trigger, scope_json, profile, authorization_attested, authorization_attested_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE scans SET status = ?, completed_at = ?, scope_json = ?, profile = ?, authorization_attested = ?, authorization_attested_at = ? WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM scans WHERE id = ?";
    private static final String SELECT_BY_ASSET = "SELECT * FROM scans WHERE asset_id = ? ORDER BY started_at DESC";
    private static final String SELECT_BY_ASSET_AND_STATUS = "SELECT * FROM scans WHERE asset_id = ? AND status = ? ORDER BY started_at DESC";
    private static final String SELECT_RECENT = "SELECT * FROM scans ORDER BY started_at DESC LIMIT ?";
    private static final String SELECT_ALL = "SELECT * FROM scans ORDER BY started_at DESC";

    @Override
    public Scan save(Scan scan) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM scans WHERE id = ?")) {
                checkPs.setString(1, scan.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            ps.setString(1, scan.status().name());
                            if (scan.completedAt() != null) ps.setLong(2, scan.completedAt()); else ps.setNull(2, Types.BIGINT);
                            ps.setString(3, scan.scope().toJson());
                            ps.setString(4, scan.profile().name());
                            ps.setInt(5, scan.authorizationAttested() ? 1 : 0);
                            if (scan.authorizationAttestedAt() != null) ps.setLong(6, scan.authorizationAttestedAt()); else ps.setNull(6, Types.BIGINT);
                            ps.setString(7, scan.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            ps.setString(1, scan.id());
                            ps.setString(2, scan.assetId());
                            ps.setString(3, scan.status().name());
                            ps.setLong(4, scan.startedAt());
                            if (scan.completedAt() != null) ps.setLong(5, scan.completedAt()); else ps.setNull(5, Types.BIGINT);
                            ps.setString(6, String.join(",", scan.providersRequested()));
                            ps.setString(7, scan.trigger().name());
                            ps.setString(8, scan.scope().toJson());
                            ps.setString(9, scan.profile().name());
                            ps.setInt(10, scan.authorizationAttested() ? 1 : 0);
                            if (scan.authorizationAttestedAt() != null) ps.setLong(11, scan.authorizationAttestedAt()); else ps.setNull(11, Types.BIGINT);
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return scan;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save scan failed", e);
        }
    }

    @Override
    public Optional<Scan> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scan by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Scan> findByAssetId(String assetId) {
        List<Scan> scans = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ASSET)) {
            ps.setString(1, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) scans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scans by asset failed", e);
        }
        return scans;
    }

    @Override
    public List<Scan> findByAssetIdAndStatus(String assetId, Scan.ScanStatus status) {
        List<Scan> scans = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ASSET_AND_STATUS)) {
            ps.setString(1, assetId);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) scans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scans by asset and status failed", e);
        }
        return scans;
    }

    @Override
    public List<Scan> findRecent(int limit) {
        List<Scan> scans = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RECENT)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) scans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find recent scans failed", e);
        }
        return scans;
    }

    @Override
    public List<Scan> findAll() {
        List<Scan> scans = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) scans.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all scans failed", e);
        }
        return scans;
    }

    private Scan mapRow(ResultSet rs) throws SQLException {
        String providersStr = rs.getString("providers_requested");
        java.util.List<String> providers = providersStr.isEmpty() ? java.util.List.of() :
            java.util.Arrays.asList(providersStr.split(","));
        String scopeJson = rs.getString("scope_json");
        com.cybertrace.core.domain.ScanScope scope = scopeJson != null && !scopeJson.isBlank()
            ? com.cybertrace.core.domain.ScanScope.fromJson(scopeJson)
            : com.cybertrace.core.domain.ScanScope.defaultScope();
        String profileStr = rs.getString("profile");
        com.cybertrace.core.domain.ScanProfile profile = profileStr != null && !profileStr.isBlank()
            ? com.cybertrace.core.domain.ScanProfile.valueOf(profileStr)
            : com.cybertrace.core.domain.ScanProfile.STANDARD;
        boolean attested = rs.getInt("authorization_attested") == 1;
        Long attestedAt = rs.getObject("authorization_attested_at") != null ? rs.getLong("authorization_attested_at") : null;
        return new Scan(
            rs.getString("id"),
            rs.getString("asset_id"),
            Scan.ScanStatus.valueOf(rs.getString("status")),
            rs.getLong("started_at"),
            rs.getObject("completed_at") != null ? rs.getLong("completed_at") : null,
            providers,
            ScanTrigger.valueOf(rs.getString("trigger")),
            scope,
            profile,
            attested,
            attestedAt
        );
    }
}