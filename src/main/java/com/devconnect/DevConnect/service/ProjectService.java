package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.controller.ProjectController.CreateProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.PatchProjectRequest;
import com.devconnect.DevConnect.controller.ProjectController.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.controller.ProjectController.ProjectResponse;
import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();
    Optional<ProjectResponse> getProjectById(Long projectId);
    List<ProjectResponse> getProjectBySkill(String skill);
    List<ProjectResponse> getProjectByDeveloperId(Long developerId);
    Optional<ProjectResponse> createProject(CreateProjectRequest request);
    Optional<ProjectResponse> replaceProject(Long projectId, UpdateProjectRequest request);
    Optional<ProjectResponse> updateProject(Long projectId, PatchProjectRequest request);
}
