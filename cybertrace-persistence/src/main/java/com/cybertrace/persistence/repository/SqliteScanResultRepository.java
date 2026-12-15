package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.ScanResult;
import com.cybertrace.core.port.ScanResultRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteScanResultRepository implements ScanResultRepository {
    private final DataSource dataSource;

    public SqliteScanResultRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO scan_results (id, scan_id, provider, provider_scan_id, status, started_at, completed_at, findings_json, error, duration_ms)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE scan_results SET provider_scan_id = ?, status = ?, completed_at = ?, findings_json = ?, error = ?, duration_ms = ? WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM scan_results WHERE id = ?";
    private static final String SELECT_BY_SCAN = "SELECT * FROM scan_results WHERE scan_id = ? ORDER BY started_at DESC";
    private static final String SELECT_BY_SCAN_AND_PROVIDER = "SELECT * FROM scan_results WHERE scan_id = ? AND provider = ?";
    private static final String DELETE_BY_SCAN = "DELETE FROM scan_results WHERE scan_id = ?";

    @Override
    public ScanResult save(ScanResult result) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM scan_results WHERE id = ?")) {
                checkPs.setString(1, result.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            setResultParams(ps, result, 1);
                            ps.setString(11, result.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            setResultParams(ps, result, 1);
                            ps.setString(11, result.id());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return result;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save scan result failed", e);
        }
    }

    private void setResultParams(PreparedStatement ps, ScanResult result, int startIdx) throws SQLException {
        ps.setString(startIdx++, result.scanId());
        ps.setString(startIdx++, result.provider());
        ps.setString(startIdx++, result.providerScanId());
        ps.setString(startIdx++, result.status().name());
        ps.setLong(startIdx++, result.startedAt());
        if (result.completedAt() != null) ps.setLong(startIdx++, result.completedAt()); else ps.setNull(startIdx++, Types.BIGINT);
        ps.setString(startIdx++, result.findingsJson());
        ps.setString(startIdx++, result.error());
        if (result.durationMs() != null) ps.setLong(startIdx++, result.durationMs()); else ps.setNull(startIdx++, Types.BIGINT);
    }

    @Override
    public Optional<ScanResult> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scan result by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ScanResult> findByScanId(String scanId) {
        List<ScanResult> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SCAN)) {
            ps.setString(1, scanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scan results by scan failed", e);
        }
        return results;
    }

    @Override
    public Optional<ScanResult> findByScanIdAndProvider(String scanId, String provider) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SCAN_AND_PROVIDER)) {
            ps.setString(1, scanId);
            ps.setString(2, provider);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find scan result by scan and provider failed", e);
        }
        return Optional.empty();
    }

    @Override
    public void deleteByScanId(String scanId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_SCAN)) {
            ps.setString(1, scanId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete scan results by scan failed", e);
        }
    }

    private ScanResult mapRow(ResultSet rs) throws SQLException {
        return new ScanResult(
            rs.getString("id"),
            rs.getString("scan_id"),
            rs.getString("provider"),
            rs.getString("provider_scan_id"),
            ScanResult.ScanResultStatus.valueOf(rs.getString("status")),
            rs.getLong("started_at"),
            rs.getObject("completed_at") != null ? rs.getLong("completed_at") : null,
            rs.getString("findings_json"),
            rs.getString("error"),
            rs.getObject("duration_ms") != null ? rs.getLong("duration_ms") : null
        );
    }
}