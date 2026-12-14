package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Report;
import com.cybertrace.core.port.ReportRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteReportRepository implements ReportRepository {
    private final DataSource dataSource;

    public SqliteReportRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO reports (id, name, format, scope_json, options_json, file_path, file_size, generated_at, generated_by)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String SELECT_BY_ID = "SELECT * FROM reports WHERE id = ?";
    private static final String SELECT_ALL = "SELECT * FROM reports ORDER BY generated_at DESC";
    private static final String DELETE_BY_ID = "DELETE FROM reports WHERE id = ?";

    @Override
    public Report save(Report report) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, report.id());
            ps.setString(2, report.name());
            ps.setString(3, report.format().name());
            ps.setString(4, report.scopeJson());
            ps.setString(5, report.optionsJson());
            ps.setString(6, report.filePath());
            if (report.fileSize() != null) ps.setLong(7, report.fileSize()); else ps.setNull(7, Types.BIGINT);
            ps.setLong(8, report.generatedAt());
            ps.setString(9, report.generatedBy());
            ps.executeUpdate();
            return report;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save report failed", e);
        }
    }

    @Override
    public Optional<Report> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find report by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Report> findAll() {
        List<Report> reports = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) reports.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all reports failed", e);
        }
        return reports;
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete report failed", e);
        }
    }

    private Report mapRow(ResultSet rs) throws SQLException {
        return new Report(
            rs.getString("id"),
            rs.getString("name"),
            Report.ReportFormat.valueOf(rs.getString("format")),
            rs.getString("scope_json"),
            rs.getString("options_json"),
            rs.getString("file_path"),
            rs.getObject("file_size") != null ? rs.getLong("file_size") : null,
            rs.getLong("generated_at"),
            rs.getString("generated_by")
        );
    }
}