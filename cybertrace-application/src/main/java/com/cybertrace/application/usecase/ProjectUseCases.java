package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Project;
import com.cybertrace.core.port.ProjectRepository;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Optional;

public class ProjectUseCases {
    private final ProjectRepository repository;

    public ProjectUseCases(ProjectRepository repository) {
        this.repository = repository;
    }

    public Project create(String name) {
        return repository.save(Project.create(name));
    }

    public Optional<Project> get(String id) {
        return repository.findById(id);
    }

    public List<Project> list() {
        return repository.findAll();
    }

    public Project update(String id, String name) {
        return repository.findById(id)
            .map(p -> repository.save(p.withName(name)))
            .orElseThrow(() -> new ValidationException("Project not found: " + id));
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}