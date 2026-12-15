package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Project;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.port.ProjectRepository;
import com.cybertrace.persistence.SqliteDatabase;
import com.cybertrace.persistence.FlywayConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SqliteAssetRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteDatabase database;
    private AssetRepository repository;
    private ProjectRepository projectRepository;
    private Project testProject;

    @BeforeEach
    void setUp() {
        Path dbPath = tempDir.resolve("test.db");
        database = new SqliteDatabase(dbPath.toString());
        FlywayConfig.migrate(database.dataSource());
        repository = new SqliteAssetRepository(database.dataSource());
        projectRepository = new SqliteProjectRepository(database.dataSource());
        // Create a test project
        testProject = projectRepository.save(Project.create("Test Project"));
    }

    @AfterEach
    void tearDown() {
        database.close();
    }

    private String projectId() {
        return testProject.id();
    }

    @Test
    void saveAndFindById_worksCorrectly() {
        Asset asset = Asset.create(projectId(), Asset.AssetType.URL, "https://example.com", "Example");
        Asset saved = repository.save(asset);

        assertEquals(asset.id(), saved.id());
        assertEquals(asset.projectId(), saved.projectId());
        assertEquals(asset.type(), saved.type());
        assertEquals(asset.value(), saved.value());

        Optional<Asset> found = repository.findById(asset.id());
        assertTrue(found.isPresent());
        assertEquals(asset.id(), found.get().id());
        assertEquals(asset.value(), found.get().value());
    }

    @Test
    void findByProjectId_returnsAssetsForProject() {
        Asset a1 = Asset.create(projectId(), Asset.AssetType.URL, "https://example1.com", "Example 1");
        Asset a2 = Asset.create(projectId(), Asset.AssetType.URL, "https://example2.com", "Example 2");
        Project otherProject = projectRepository.save(Project.create("Other Project"));
        Asset a3 = Asset.create(otherProject.id(), Asset.AssetType.URL, "https://example3.com", "Example 3");

        repository.save(a1);
        repository.save(a2);
        repository.save(a3);

        List<Asset> project1Assets = repository.findByProjectId(projectId());
        assertEquals(2, project1Assets.size());

        List<Asset> otherProjectAssets = repository.findByProjectId(otherProject.id());
        assertEquals(1, otherProjectAssets.size());
    }

    @Test
    void findByProjectIdAndType_filtersByType() {
        Asset a1 = Asset.create(projectId(), Asset.AssetType.URL, "https://example1.com", "Example 1");
        Asset a2 = Asset.create(projectId(), Asset.AssetType.DOMAIN, "example2.com", "Example 2");
        Asset a3 = Asset.create(projectId(), Asset.AssetType.IP, "192.0.2.1", "Example 3");

        repository.save(a1);
        repository.save(a2);
        repository.save(a3);

        List<Asset> urls = repository.findByProjectIdAndType(projectId(), Asset.AssetType.URL);
        assertEquals(1, urls.size());
        assertEquals(Asset.AssetType.URL, urls.get(0).type());

        List<Asset> domains = repository.findByProjectIdAndType(projectId(), Asset.AssetType.DOMAIN);
        assertEquals(1, domains.size());
        assertEquals(Asset.AssetType.DOMAIN, domains.get(0).type());
    }

    @Test
    void existsByValue_returnsTrueForDuplicate() {
        Asset asset = Asset.create(projectId(), Asset.AssetType.URL, "https://example.com", "Example");
        repository.save(asset);

        assertTrue(repository.existsByValue(projectId(), "https://example.com"));
        assertFalse(repository.existsByValue(projectId(), "https://other.com"));
        Project otherProject = projectRepository.save(Project.create("Other Project"));
        assertFalse(repository.existsByValue(otherProject.id(), "https://example.com"));
    }

    @Test
    void deleteById_removesAsset() {
        Asset asset = Asset.create(projectId(), Asset.AssetType.URL, "https://example.com", "Example");
        repository.save(asset);

        repository.deleteById(asset.id());

        Optional<Asset> found = repository.findById(asset.id());
        assertTrue(found.isEmpty());
    }

    @Test
    void update_updatesDisplayName() {
        Asset asset = Asset.create(projectId(), Asset.AssetType.URL, "https://example.com", "Original");
        repository.save(asset);

        Asset updated = asset.withDisplayName("Updated");
        repository.save(updated);

        Optional<Asset> found = repository.findById(asset.id());
        assertTrue(found.isPresent());
        assertEquals("Updated", found.get().displayName());
    }
}
