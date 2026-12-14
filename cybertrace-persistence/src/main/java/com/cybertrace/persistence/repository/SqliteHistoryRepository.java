package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.HistoryEntry;
import com.cybertrace.core.port.HistoryRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class SqliteHistoryRepository implements HistoryRepository {
    private final DataSource dataSource;

    public SqliteHistoryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO history_entries (id, scan_id, provider, method, endpoint, status_code, duration_ms, request_sanitized, response_sanitized, error, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM history_entries WHERE id = ?";
    private static final String SELECT_BY_SCAN = "SELECT * FROM history_entries WHERE scan_id = ? ORDER BY created_at DESC";
    private static final String SELECT_BY_PROVIDER = "SELECT * FROM history_entries WHERE provider = ? ORDER BY created_at DESC";
    private static final String SELECT_BY_STATUS = "SELECT * FROM history_entries WHERE status_code = ? ORDER BY created_at DESC";

    @Override
    public HistoryEntry save(HistoryEntry entry) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, entry.id());
            ps.setString(2, entry.scanId());
            ps.setString(3, entry.provider());
            ps.setString(4, entry.method());
            ps.setString(5, entry.endpoint());
            if (entry.statusCode() != null) ps.setInt(6, entry.statusCode()); else ps.setNull(6, Types.INTEGER);
            ps.setLong(7, entry.durationMs());
            ps.setString(8, entry.requestSanitized());
            ps.setString(9, entry.responseSanitized());
            ps.setString(10, entry.error());
            ps.setLong(11, entry.createdAt());
            ps.executeUpdate();
            return entry;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save history entry failed", e);
        }
    }

    @Override
    public Optional<HistoryEntry> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find history by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<HistoryEntry> findByScanId(String scanId) {
        List<HistoryEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SCAN)) {
            ps.setString(1, scanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) entries.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find history by scan failed", e);
        }
        return entries;
    }

    @Override
    public List<HistoryEntry> findByProvider(String provider) {
        List<HistoryEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PROVIDER)) {
            ps.setString(1, provider);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) entries.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find history by provider failed", e);
        }
        return entries;
    }

    @Override
    public List<HistoryEntry> findByStatusCode(int statusCode) {
        List<HistoryEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STATUS)) {
            ps.setInt(1, statusCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) entries.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find history by status failed", e);
        }
        return entries;
    }

    @Override
    public List<HistoryEntry> findAll(Set<String> providers, Set<Integer> statusCodes, long startDate, long endDate, int limit) {
        List<HistoryEntry> entries = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM history_entries WHERE 1=1");
        
        if (!providers.isEmpty()) {
            sql.append(" AND provider IN (").append("?,".repeat(providers.size())).deleteCharAt(sql.length()-1).append(")");
        }
        if (!statusCodes.isEmpty()) {
            sql.append(" AND status_code IN (").append("?,".repeat(statusCodes.size())).deleteCharAt(sql.length()-1).append(")");
        }
        if (startDate > 0) sql.append(" AND created_at >= ?");
        if (endDate > 0) sql.append(" AND created_at <= ?");
        sql.append(" ORDER BY created_at DESC LIMIT ?");

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (String p : providers) ps.setString(idx++, p);
            for (Integer s : statusCodes) ps.setInt(idx++, s);
            if (startDate > 0) ps.setLong(idx++, startDate);
            if (endDate > 0) ps.setLong(idx++, endDate);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) entries.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find history with filters failed", e);
        }
        return entries;
    }

    private HistoryEntry mapRow(ResultSet rs) throws SQLException {
        return new HistoryEntry(
            rs.getString("id"),
            rs.getString("scan_id"),
            rs.getString("provider"),
            rs.getString("method"),
            rs.getString("endpoint"),
            rs.getObject("status_code") != null ? rs.getInt("status_code") : null,
            rs.getLong("duration_ms"),
            rs.getString("request_sanitized"),
            rs.getString("response_sanitized"),
            rs.getString("error"),
            rs.getLong("created_at")
        );
    }
}