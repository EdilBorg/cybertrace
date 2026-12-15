package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.exception.PersistenceException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteAssetRepository implements AssetRepository {
    private final DataSource dataSource;

    public SqliteAssetRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT = """
        INSERT INTO assets (id, project_id, type, value, display_name, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE = """
        UPDATE assets SET display_name = ?, updated_at = ? WHERE id = ?
        """;

    private static final String SELECT_BY_ID = "SELECT id, project_id, type, value, display_name, created_at, updated_at FROM assets WHERE id = ?";
    private static final String SELECT_BY_PROJECT = "SELECT id, project_id, type, value, display_name, created_at, updated_at FROM assets WHERE project_id = ? ORDER BY created_at DESC";
    private static final String SELECT_BY_PROJECT_AND_TYPE = "SELECT id, project_id, type, value, display_name, created_at, updated_at FROM assets WHERE project_id = ? AND type = ? ORDER BY created_at DESC";
    private static final String SELECT_ALL = "SELECT id, project_id, type, value, display_name, created_at, updated_at FROM assets ORDER BY created_at DESC";
    private static final String DELETE_BY_ID = "DELETE FROM assets WHERE id = ?";
    private static final String EXISTS_BY_VALUE = "SELECT 1 FROM assets WHERE project_id = ? AND value = ?";

    @Override
    public Asset save(Asset asset) {
        try (Connection conn = dataSource.getConnection()) {
            // Check if record exists
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT 1 FROM assets WHERE id = ?")) {
                checkPs.setString(1, asset.id());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        // Update existing
                        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
                            ps.setString(1, asset.displayName());
                            ps.setLong(2, asset.updatedAt());
                            ps.setString(3, asset.id());
                            ps.executeUpdate();
                        }
                    } else {
                        // Insert new
                        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                            ps.setString(1, asset.id());
                            ps.setString(2, asset.projectId());
                            ps.setString(3, asset.type().name());
                            ps.setString(4, asset.value());
                            ps.setString(5, asset.displayName());
                            ps.setLong(6, asset.createdAt());
                            ps.setLong(7, asset.updatedAt());
                            ps.executeUpdate();
                        }
                    }
                }
            }
            return asset;
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONSTRAINT_VIOLATION, "Save asset failed", e);
        }
    }

    @Override
    public Optional<Asset> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find asset by id failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Asset> findByProjectId(String projectId) {
        List<Asset> assets = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PROJECT)) {
            ps.setString(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) assets.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find assets by project failed", e);
        }
        return assets;
    }

    @Override
    public List<Asset> findByProjectIdAndType(String projectId, Asset.AssetType type) {
        List<Asset> assets = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PROJECT_AND_TYPE)) {
            ps.setString(1, projectId);
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) assets.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find assets by project and type failed", e);
        }
        return assets;
    }

    @Override
    public List<Asset> findAll() {
        List<Asset> assets = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) assets.add(mapRow(rs));
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Find all assets failed", e);
        }
        return assets;
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Delete asset failed", e);
        }
    }

    @Override
    public boolean existsByValue(String projectId, String value) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_VALUE)) {
            ps.setString(1, projectId);
            ps.setString(2, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenceException(PersistenceException.Code.CONNECTION_FAILED, "Check asset exists failed", e);
        }
    }

    private Asset mapRow(ResultSet rs) throws SQLException {
        return new Asset(
            rs.getString("id"),
            rs.getString("project_id"),
            Asset.AssetType.valueOf(rs.getString("type")),
            rs.getString("value"),
            rs.getString("display_name"),
            rs.getLong("created_at"),
            rs.getLong("updated_at")
        );
    }
}