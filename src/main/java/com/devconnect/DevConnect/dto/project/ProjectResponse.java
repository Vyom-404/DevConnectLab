package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

/** Bounded API representation; the owning developer is exposed by ID. */
public record ProjectResponse(Long projectId, String projectTitle, String projectDescription,
        List<String> skills, Long developerId, LocalDateTime projectCreatedAt, String gitHubUrl) { }
