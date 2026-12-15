package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteAuthorizationRepository implements AuthorizationRepository {
    private final DataSource dataSource;

    public SqliteAuthorizationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO authorizations (asset_id, authorized_by, auth_type, reference, evidence_path, scope_json,
                                   confirmed_at, expires_at, active_scan_allowed, active_scan_confirmed_at, active_scan_confirmed_by, id)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE authorizations SET asset_id = ?, authorized_by = ?, auth_type = ?, reference = ?, evidence_path = ?,
                                  scope_json = ?, confirmed_at = ?, expires_at = ?, active_scan_allowed = ?,
                                  active_scan_confirmed_at = ?, active_scan_confirmed_by = ?
        WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM authorizations WHERE id = ?";
    private static final String SELECT_BY_ASSET = "SELECT * FROM authorizations WHERE asset_id = ?";
    private static final String SELECT_ALL = "SELECT * FROM authorizations ORDER BY confirmed_at DESC";
    private static final String DELETE_BY_ID = "DELETE FROM authorizations WHERE id = ?";
    private static final String DELETE_BY_ASSET = "DELETE FROM authorizations WHERE asset_id = ?";

    @Override
    public Authorization save(Authorization auth) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM authorizations WHERE id = ?")) {
                checkPs.setString(1, auth.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            setAuthParams(ps, auth, 1);
                            ps.setString(12, auth.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            setAuthParams(ps, auth, 1);
                            ps.setString(12, auth.id());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return auth;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save authorization failed", e);
        }
    }

    private void setAuthParams(PreparedStatement ps, Authorization auth, int startIdx) throws SQLException {
        ps.setString(startIdx++, auth.assetId());
        ps.setString(startIdx++, auth.authorizedBy());
        ps.setString(startIdx++, auth.authType().name());
        ps.setString(startIdx++, auth.reference());
        ps.setString(startIdx++, auth.evidencePath());
        ps.setString(startIdx++, auth.scopeJson());
        ps.setLong(startIdx++, auth.confirmedAt());
        if (auth.expiresAt() != null) ps.setLong(startIdx++, auth.expiresAt()); else ps.setNull(startIdx++, Types.BIGINT);
        ps.setInt(startIdx++, auth.activeScanAllowed() ? 1 : 0);
        if (auth.activeScanConfirmedAt() != null) ps.setLong(startIdx++, auth.activeScanConfirmedAt()); else ps.setNull(startIdx++, Types.BIGINT);
        ps.setString(startIdx, auth.activeScanConfirmedBy());
    }

    @Override
    public Optional<Authorization> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find authorization by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Authorization> findByAssetId(String assetId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ASSET)) {
            ps.setString(1, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find authorization by asset failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Authorization> findAll() {
        List<Authorization> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all authorizations failed", e);
        }
        return list;
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete authorization failed", e);
        }
    }

    @Override
    public void deleteByAssetId(String assetId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ASSET)) {
            ps.setString(1, assetId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete authorization by asset failed", e);
        }
    }

    private Authorization mapRow(ResultSet rs) throws SQLException {
        return new Authorization(
            rs.getString("id"),
            rs.getString("asset_id"),
            rs.getString("authorized_by"),
            Authorization.AuthType.valueOf(rs.getString("auth_type")),
            rs.getString("reference"),
            rs.getString("evidence_path"),
            rs.getString("scope_json"),
            rs.getLong("confirmed_at"),
            rs.getObject("expires_at") != null ? rs.getLong("expires_at") : null,
            rs.getInt("active_scan_allowed") == 1,
            rs.getObject("active_scan_confirmed_at") != null ? rs.getLong("active_scan_confirmed_at") : null,
            rs.getString("active_scan_confirmed_by")
        );
    }
}
