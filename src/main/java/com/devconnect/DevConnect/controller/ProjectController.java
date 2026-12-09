package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    public static class CreateProjectRequest extends ProjectInput { }
    public static class UpdateProjectRequest extends ProjectInput { }
    /** Null values, whether omitted or explicit, are unchanged. Send an empty skills list to clear skills. */
    public static class PatchProjectRequest {
        @jakarta.validation.constraints.NotBlank private String projectTitle;
        @jakarta.validation.constraints.NotBlank private String projectDescription;
        private String gitHubUrl;
        private java.util.List<String> skills;
        @jakarta.validation.constraints.Positive private Long developerId;
        public String getProjectTitle(){return projectTitle;} public void setProjectTitle(String v){projectTitle=v;}
        public String getProjectDescription(){return projectDescription;} public void setProjectDescription(String v){projectDescription=v;}
        public String getGitHubUrl(){return gitHubUrl;} public void setGitHubUrl(String v){gitHubUrl=v;}
        public java.util.List<String> getSkills(){return skills;} public void setSkills(java.util.List<String> v){skills=v;}
        public Long getDeveloperId(){return developerId;} public void setDeveloperId(Long v){developerId=v;}
    }
    /** Editable project fields for create and full replacement; project ID and creation time are server-controlled. */
    public static class ProjectInput {
        @jakarta.validation.constraints.NotBlank private String projectTitle;
        @jakarta.validation.constraints.NotBlank private String projectDescription;
        private String gitHubUrl;
        private java.util.List<String> skills;
        @jakarta.validation.constraints.NotNull private Long developerId;
        public String getProjectTitle(){return projectTitle;} public void setProjectTitle(String v){projectTitle=v;}
        public String getProjectDescription(){return projectDescription;} public void setProjectDescription(String v){projectDescription=v;}
        public String getGitHubUrl(){return gitHubUrl;} public void setGitHubUrl(String v){gitHubUrl=v;}
        public java.util.List<String> getSkills(){return skills;} public void setSkills(java.util.List<String> v){skills=v;}
        public Long getDeveloperId(){return developerId;} public void setDeveloperId(Long v){developerId=v;}
    }
    public record ProjectResponse(Long projectId, String projectTitle, String projectDescription,
            java.util.List<String> skills, Long developerId, java.time.LocalDateTime projectCreatedAt, String gitHubUrl) {
        static ProjectResponse from(Project p) { return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getProjectDescription(), p.getSkills(), p.getProjectOwner().getId(), p.getProjectCreatedAt(), p.getGitHubUrl()); }
    }
    private final ProjectService projectService;
    public ProjectController(ProjectService projectService) { this.projectService = projectService; }

    @GetMapping
    public List<ProjectResponse> getAllProjects() {
        return projectService.getAllProjects().stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return projectService.getProjectById(projectId).map(p -> ResponseEntity.ok(ProjectResponse.from(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<ProjectResponse> getProjectBySkill(@RequestParam String skill) {
        return projectService.getProjectBySkill(skill).stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponse> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return projectService.getProjectByDeveloperId(developerId).stream().map(ProjectResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request).map(p -> ResponseEntity.status(HttpStatus.CREATED).body(ProjectResponse.from(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request) {
        return projectService.replaceProject(projectId, request).map(p -> ResponseEntity.ok(ProjectResponse.from(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long projectId,
            @Valid @RequestBody PatchProjectRequest request) {
        return projectService.updateProject(projectId, request).map(p -> ResponseEntity.ok(ProjectResponse.from(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
