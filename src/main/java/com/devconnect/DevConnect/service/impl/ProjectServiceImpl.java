package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.controller.ProjectController.CreateProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.PatchProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.UpdateProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.ProjectResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() { return projectRepository.findAll().stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long id) { return projectRepository.findById(id).map(this::toResponse); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) { return projectRepository.findDistinctBySkill(skill).stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) { return projectRepository.findDistinctByProjectOwner_Id(developerId).stream().map(this::toResponse).toList(); }

    @Transactional
    public Optional<ProjectResponse> createProject(CreateProjectRequest request) {
        Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
        if (owner.isEmpty()) return Optional.empty();
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle()); project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? List.of() : request.getSkills());
        project.setProjectOwner(owner.get()); project.setGitHubUrl(request.getGitHubUrl());
        return Optional.of(toResponse(projectRepository.save(project)));
    }

    @Transactional
    public Optional<ProjectResponse> replaceProject(Long id, UpdateProjectRequest request) {
        Optional<Project> found = projectRepository.findById(id);
        Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
        if (found.isEmpty() || owner.isEmpty()) return Optional.empty();
        Project project = found.get();
        project.setProjectTitle(request.getProjectTitle()); project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? List.of() : request.getSkills());
        project.setProjectOwner(owner.get()); project.setGitHubUrl(request.getGitHubUrl());
        return Optional.of(toResponse(projectRepository.save(project)));
    }

    @Transactional
    public Optional<ProjectResponse> updateProject(Long id, PatchProjectRequest request) {
        Optional<Project> found = projectRepository.findById(id);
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
        return Optional.of(toResponse(projectRepository.save(project)));
    }

    private ProjectResponse toResponse(Project p) {
        return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getProjectDescription(),
                p.getSkills(), p.getProjectOwner().getId(), p.getProjectCreatedAt(), p.getGitHubUrl());
    }
}
