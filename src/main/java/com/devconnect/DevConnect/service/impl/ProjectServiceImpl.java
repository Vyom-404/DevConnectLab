package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.controller.ProjectController.CreateProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.PatchProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final EntityManager entityManager;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(EntityManager entityManager, DeveloperRepository developerRepository) {
        this.entityManager = entityManager;
        this.developerRepository = developerRepository;
    }

    public List<Project> getAllProjects() { return entityManager.createQuery("select p from Project p", Project.class).getResultList(); }
    public Optional<Project> getProjectById(Long id) { return Optional.ofNullable(entityManager.find(Project.class, id)); }
    public List<Project> getProjectBySkill(String skill) { return entityManager.createQuery("select distinct p from Project p join p.skills s where lower(s)=lower(:skill)", Project.class).setParameter("skill", skill).getResultList(); }
    public List<Project> getProjectByDeveloperId(Long developerId) { return entityManager.createQuery("select p from Project p where p.projectOwner.id=:id", Project.class).setParameter("id", developerId).getResultList(); }

    @Transactional
    public Optional<Project> createProject(CreateProjectRequest request) {
        Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
        if (owner.isEmpty()) return Optional.empty();
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle()); project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? List.of() : request.getSkills());
        project.setProjectOwner(owner.get()); project.setGitHubUrl(request.getGitHubUrl());
        entityManager.persist(project); return Optional.of(project);
    }

    @Transactional
    public Optional<Project> replaceProject(Long id, UpdateProjectRequest request) {
        Optional<Project> found = Optional.ofNullable(entityManager.find(Project.class, id));
        Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
        if (found.isEmpty() || owner.isEmpty()) return Optional.empty();
        Project project = found.get();
        project.setProjectTitle(request.getProjectTitle()); project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? List.of() : request.getSkills());
        project.setProjectOwner(owner.get()); project.setGitHubUrl(request.getGitHubUrl());
        return Optional.of(entityManager.merge(project));
    }

    @Transactional
    public Optional<Project> updateProject(Long id, PatchProjectRequest request) {
        Optional<Project> found = Optional.ofNullable(entityManager.find(Project.class, id));
        if (found.isEmpty()) return Optional.empty();
        Project project = found.get();
        if (request.getDeveloperId() != null) {
            Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
            if (owner.isEmpty()) return Optional.empty();
            project.setProjectOwner(owner.get());
        }
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getProjectDescription() != null) project.setProjectDescription(request.getProjectDescription());
        if (request.getSkills() != null) project.setSkills(request.getSkills());
        if (request.getGitHubUrl() != null) project.setGitHubUrl(request.getGitHubUrl());
        return Optional.of(entityManager.merge(project));
    }
}
