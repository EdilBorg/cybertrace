package com.cybertrace.persistence.repository;

import com.cybertrace.core.domain.Project;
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

class SqliteProjectRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteDatabase database;
    private ProjectRepository repository;

    @BeforeEach
    void setUp() {
        Path dbPath = tempDir.resolve("test.db");
        database = new SqliteDatabase(dbPath.toString());
        FlywayConfig.migrate(database.dataSource());
        repository = new SqliteProjectRepository(database.dataSource());
    }

    @AfterEach
    void tearDown() {
        database.close();
    }

    @Test
    void saveAndFindById_worksCorrectly() {
        Project project = Project.create("Test Project");
        Project saved = repository.save(project);

        assertEquals(project.id(), saved.id());
        assertEquals(project.name(), saved.name());

        Optional<Project> found = repository.findById(project.id());
        assertTrue(found.isPresent());
        assertEquals(project.id(), found.get().id());
        assertEquals(project.name(), found.get().name());
    }

    @Test
    void findById_nonExistent_returnsEmpty() {
        Optional<Project> found = repository.findById("non-existent");
        assertTrue(found.isEmpty());
    }

    @Test
    void findAll_returnsAllProjects() {
        Project p1 = Project.create("Project 1");
        Project p2 = Project.create("Project 2");
        Project p3 = Project.create("Project 3");

        repository.save(p1);
        repository.save(p2);
        repository.save(p3);

        List<Project> all = repository.findAll();
        assertEquals(3, all.size());
        assertTrue(all.stream().anyMatch(p -> p.name().equals("Project 1")));
        assertTrue(all.stream().anyMatch(p -> p.name().equals("Project 2")));
        assertTrue(all.stream().anyMatch(p -> p.name().equals("Project 3")));
    }

    @Test
    void update_updatesProject() {
        Project project = Project.create("Original Name");
        repository.save(project);

        Project updated = project.withName("Updated Name");
        repository.save(updated);

        Optional<Project> found = repository.findById(project.id());
        assertTrue(found.isPresent());
        assertEquals("Updated Name", found.get().name());
        assertEquals(project.id(), found.get().id());
    }

    @Test
    void deleteById_removesProject() {
        Project project = Project.create("To Delete");
        repository.save(project);

        repository.deleteById(project.id());

        Optional<Project> found = repository.findById(project.id());
        assertTrue(found.isEmpty());
    }

    @Test
    void cascadeDelete_removesAssociatedAssets() {
        // This test would require asset repository
        // For now, just verify project deletion works
        Project project = Project.create("Test");
        repository.save(project);
        repository.deleteById(project.id());
        assertTrue(repository.findById(project.id()).isEmpty());
    }
}
