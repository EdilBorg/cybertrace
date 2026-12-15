package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.domain.Project;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.port.AuthorizationRepository;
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

class SqliteAuthorizationRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteDatabase database;
    private AuthorizationRepository repository;
    private AssetRepository assetRepository;
    private ProjectRepository projectRepository;
    private Asset testAsset;

    @BeforeEach
    void setUp() {
        Path dbPath = tempDir.resolve("test.db");
        database = new SqliteDatabase(dbPath.toString());
        FlywayConfig.migrate(database.dataSource());
        repository = new SqliteAuthorizationRepository(database.dataSource());
        assetRepository = new SqliteAssetRepository(database.dataSource());
        projectRepository = new SqliteProjectRepository(database.dataSource());
        // Create test project and asset
        Project project = projectRepository.save(Project.create("Test Project"));
        testAsset = assetRepository.save(Asset.create(project.id(), Asset.AssetType.URL, "https://example.com", "Example"));
    }

    @AfterEach
    void tearDown() {
        database.close();
    }

    private String assetId() {
        return testAsset.id();
    }

    @Test
    void saveAndFindById_worksCorrectly() {
        ScanScope scope = ScanScope.defaultScope();
        Authorization auth = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);
        Authorization saved = repository.save(auth);

        assertEquals(auth.id(), saved.id());
        assertEquals(auth.assetId(), saved.assetId());
        assertEquals(auth.authorizedBy(), saved.authorizedBy());

        Optional<Authorization> found = repository.findById(auth.id());
        assertTrue(found.isPresent());
        assertEquals(auth.id(), found.get().id());
    }

    @Test
    void findByAssetId_returnsAuthorization() {
        ScanScope scope = ScanScope.defaultScope();
        Authorization auth = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);
        repository.save(auth);

        Optional<Authorization> found = repository.findByAssetId(assetId());
        assertTrue(found.isPresent());
        assertEquals(auth.id(), found.get().id());
        assertEquals(assetId(), found.get().assetId());
    }

    @Test
    void findByAssetId_nonExistent_returnsEmpty() {
        Optional<Authorization> found = repository.findByAssetId("non-existent");
        assertTrue(found.isEmpty());
    }

    @Test
    void isExpired_returnsCorrectValue() {
        ScanScope scope = ScanScope.defaultScope();
        long past = System.currentTimeMillis() - 86400000;
        long future = System.currentTimeMillis() + 86400000;

        Authorization expired = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, past);
        // Need a different asset for the second authorization
        Asset otherAsset = assetRepository.save(Asset.create(testAsset.projectId(), Asset.AssetType.DOMAIN, "other.com", "Other"));
        Authorization valid = Authorization.create(otherAsset.id(), "Jane Doe", Authorization.AuthType.WRITTEN,
            "Contract-456", "/path/to/evidence2.pdf", scope, future);

        assertTrue(expired.isExpired());
        assertFalse(valid.isExpired());
    }

    @Test
    void activeScanAllowed_tracksCorrectly() {
        ScanScope scope = ScanScope.defaultScope();
        Authorization auth = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);

        assertFalse(auth.activeScanAllowed());
        assertNull(auth.activeScanConfirmedBy());

        Authorization withActive = auth.withActiveScanAllowed(true, "Admin User");
        assertTrue(withActive.activeScanAllowed());
        assertEquals("Admin User", withActive.activeScanConfirmedBy());
        assertNotNull(withActive.activeScanConfirmedAt());
    }

    @Test
    void deleteByAssetId_removesAuthorization() {
        ScanScope scope = ScanScope.defaultScope();
        Authorization auth = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);
        repository.save(auth);

        repository.deleteByAssetId(assetId());

        Optional<Authorization> found = repository.findByAssetId(assetId());
        assertTrue(found.isEmpty());
    }

    @Test
    void findAll_returnsAllAuthorizations() {
        ScanScope scope = ScanScope.defaultScope();
        Asset otherAsset = assetRepository.save(Asset.create(testAsset.projectId(), Asset.AssetType.DOMAIN, "other.com", "Other"));
        Authorization a1 = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);
        Authorization a2 = Authorization.create(otherAsset.id(), "Jane Doe", Authorization.AuthType.CONTRACT,
            "Contract-456", "/path/to/evidence2.pdf", scope, System.currentTimeMillis() + 86400000);

        repository.save(a1);
        repository.save(a2);

        List<Authorization> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void uniqueConstraint_preventsDuplicateAssetId() {
        ScanScope scope = ScanScope.defaultScope();
        Authorization auth1 = Authorization.create(assetId(), "John Doe", Authorization.AuthType.WRITTEN,
            "Contract-123", "/path/to/evidence.pdf", scope, System.currentTimeMillis() + 86400000);
        // Need a different asset for the second authorization
        Asset otherAsset = assetRepository.save(Asset.create(testAsset.projectId(), Asset.AssetType.DOMAIN, "other.com", "Other"));
        Authorization auth2 = Authorization.create(otherAsset.id(), "Jane Doe", Authorization.AuthType.CONTRACT,
            "Contract-456", "/path/to/evidence2.pdf", scope, System.currentTimeMillis() + 86400000);

        repository.save(auth1);
        // This should not throw since it's a different asset
        repository.save(auth2);

        // Now try to create another authorization for the same asset
        Authorization auth3 = Authorization.create(assetId(), "Bob Smith", Authorization.AuthType.VERBAL,
            "Contract-789", "/path/to/evidence3.pdf", scope, System.currentTimeMillis() + 86400000);
        assertThrows(Exception.class, () -> repository.save(auth3));
    }
}
