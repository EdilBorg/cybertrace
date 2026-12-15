package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.port.FindingRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class SqliteFindingRepository implements FindingRepository {
    private final DataSource dataSource;

    public SqliteFindingRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO findings (id, scan_result_id, provider_finding_id, title, description, severity, confidence, category, cwe_id, cvss_vector, status, first_seen, last_seen, correlated_finding_id)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE findings SET status = ?, last_seen = ?, correlated_finding_id = ? WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM findings WHERE id = ?";
    private static final String SELECT_BY_SCAN_RESULT = "SELECT * FROM findings WHERE scan_result_id = ? ORDER BY first_seen DESC";
    private static final String SELECT_BY_SEVERITY = "SELECT * FROM findings WHERE severity = ? ORDER BY first_seen DESC";
    private static final String SELECT_BY_STATUS = "SELECT * FROM findings WHERE status = ? ORDER BY first_seen DESC";
    private static final String SELECT_BY_PROVIDER = """
        SELECT f.* FROM findings f
        JOIN scan_results sr ON f.scan_result_id = sr.id
        WHERE sr.provider = ?
        ORDER BY f.first_seen DESC
        """;
    private static final String SELECT_CORRELATED = "SELECT * FROM findings WHERE correlated_finding_id = ?";

    @Override
    public Finding save(Finding finding) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM findings WHERE id = ?")) {
                checkPs.setString(1, finding.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            ps.setString(1, finding.status().name());
                            ps.setLong(2, finding.lastSeen());
                            ps.setString(3, finding.correlatedFindingId());
                            ps.setString(4, finding.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            setFindingParams(ps, finding, 1);
                            ps.setString(15, finding.id());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return finding;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save finding failed", e);
        }
    }

    private void setFindingParams(PreparedStatement ps, Finding finding, int startIdx) throws SQLException {
        ps.setString(startIdx++, finding.scanResultId());
        ps.setString(startIdx++, finding.providerFindingId());
        ps.setString(startIdx++, finding.title());
        ps.setString(startIdx++, finding.description());
        ps.setString(startIdx++, finding.severity().name());
        ps.setString(startIdx++, finding.confidence().name());
        ps.setString(startIdx++, finding.category());
        ps.setString(startIdx++, finding.cweId());
        ps.setString(startIdx++, finding.cvssVector());
        ps.setString(startIdx++, finding.status().name());
        ps.setLong(startIdx++, finding.firstSeen());
        ps.setLong(startIdx++, finding.lastSeen());
        ps.setString(startIdx, finding.correlatedFindingId());
    }

    @Override
    public Optional<Finding> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find finding by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Finding> findByScanResultId(String scanResultId) {
        List<Finding> findings = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SCAN_RESULT)) {
            ps.setString(1, scanResultId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings by scan result failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findByAssetId(String assetId) {
        // This requires joining through scans -> scan_results -> findings
        List<Finding> findings = new ArrayList<>();
        String sql = """
            SELECT f.* FROM findings f
            JOIN scan_results sr ON f.scan_result_id = sr.id
            JOIN scans s ON sr.scan_id = s.id
            WHERE s.asset_id = ?
            ORDER BY f.first_seen DESC
            """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings by asset failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findBySeverity(Finding.Severity severity) {
        List<Finding> findings = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SEVERITY)) {
            ps.setString(1, severity.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings by severity failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findByStatus(Finding.FindingStatus status) {
        List<Finding> findings = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STATUS)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings by status failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findByProvider(String provider) {
        List<Finding> findings = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                SELECT f.* FROM findings f
                JOIN scan_results sr ON f.scan_result_id = sr.id
                WHERE sr.provider = ?
                ORDER BY f.first_seen DESC
                """)) {
            ps.setString(1, provider);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings by provider failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findAll(Set<Finding.Severity> severities, Set<Finding.FindingStatus> statuses, Set<String> providers, long startDate, long endDate) {
        List<Finding> findings = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT f.* FROM findings f");
        if (!providers.isEmpty()) {
            sql.append(" JOIN scan_results sr ON f.scan_result_id = sr.id");
        }
        sql.append(" WHERE 1=1");
        
        if (!severities.isEmpty()) {
            sql.append(" AND f.severity IN (").append("?,".repeat(severities.size())).deleteCharAt(sql.length()-1).append(")");
        }
        if (!statuses.isEmpty()) {
            sql.append(" AND f.status IN (").append("?,".repeat(statuses.size())).deleteCharAt(sql.length()-1).append(")");
        }
        if (!providers.isEmpty()) {
            sql.append(" AND sr.provider IN (").append("?,".repeat(providers.size())).deleteCharAt(sql.length()-1).append(")");
        }
        if (startDate > 0) {
            sql.append(" AND f.first_seen >= ?");
        }
        if (endDate > 0) {
            sql.append(" AND f.first_seen <= ?");
        }
        sql.append(" ORDER BY f.first_seen DESC");

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Finding.Severity s : severities) ps.setString(idx++, s.name());
            for (Finding.FindingStatus s : statuses) ps.setString(idx++, s.name());
            for (String p : providers) ps.setString(idx++, p);
            if (startDate > 0) ps.setLong(idx++, startDate);
            if (endDate > 0) ps.setLong(idx++, endDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find findings with filters failed", e);
        }
        return findings;
    }

    @Override
    public List<Finding> findCorrelated(String correlatedFindingId) {
        List<Finding> findings = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_CORRELATED)) {
            ps.setString(1, correlatedFindingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) findings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find correlated findings failed", e);
        }
        return findings;
    }

    private Finding mapRow(ResultSet rs) throws SQLException {
        return new Finding(
            rs.getString("id"),
            rs.getString("scan_result_id"),
            rs.getString("provider_finding_id"),
            rs.getString("title"),
            rs.getString("description"),
            Finding.Severity.valueOf(rs.getString("severity")),
            Finding.Confidence.valueOf(rs.getString("confidence")),
            rs.getString("category"),
            rs.getString("cwe_id"),
            rs.getString("cvss_vector"),
            Finding.FindingStatus.valueOf(rs.getString("status")),
            rs.getLong("first_seen"),
            rs.getLong("last_seen"),
            rs.getString("correlated_finding_id")
        );
    }
}