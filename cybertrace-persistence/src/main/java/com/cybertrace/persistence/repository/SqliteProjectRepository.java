package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Project;
import com.cybertrace.core.port.ProjectRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProjectRepository implements ProjectRepository {
    private final DataSource dataSource;

    public SqliteProjectRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO projects (id, name, created_at, updated_at) VALUES (?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE projects SET name = ?, updated_at = ? WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT id, name, created_at, updated_at FROM projects WHERE id = ?";
    private static final String SELECT_ALL = "SELECT id, name, created_at, updated_at FROM projects ORDER BY created_at DESC";
    private static final String DELETE_BY_ID = "DELETE FROM projects WHERE id = ?";

    @Override
    public Project save(Project project) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM projects WHERE id = ?")) {
                checkPs.setString(1, project.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            ps.setString(1, project.name());
                            ps.setLong(2, project.updatedAt());
                            ps.setString(3, project.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            ps.setString(1, project.id());
                            ps.setString(2, project.name());
                            ps.setLong(3, project.createdAt());
                            ps.setLong(4, project.updatedAt());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return project;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save project failed", e);
        }
    }

    @Override
    public Optional<Project> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find project by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Project> findAll() {
        List<Project> projects = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                projects.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all projects failed", e);
        }
        return projects;
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete project failed", e);
        }
    }

    private Project mapRow(ResultSet rs) throws SQLException {
        return new Project(
            rs.getString("id"),
            rs.getString("name"),
            rs.getLong("created_at"),
            rs.getLong("updated_at")
        );
    }
}