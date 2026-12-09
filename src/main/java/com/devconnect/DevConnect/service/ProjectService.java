package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.controller.ProjectController.CreateProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.PatchProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Project;
import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<Project> getAllProjects();
    Optional<Project> getProjectById(Long projectId);
    List<Project> getProjectBySkill(String skill);
    List<Project> getProjectByDeveloperId(Long developerId);
    Optional<Project> createProject(CreateProjectRequest request);
    Optional<Project> replaceProject(Long projectId, UpdateProjectRequest request);
    Optional<Project> updateProject(Long projectId, PatchProjectRequest request);
}
