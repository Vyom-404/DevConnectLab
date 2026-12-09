package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.PatchDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.controller.DeveloperController.DeveloperResponse;
import java.util.List;
import java.util.Optional;

public interface DeveloperService {
    class DuplicateDeveloperException extends RuntimeException { }

    List<DeveloperResponse> getAllDevelopers();
    Optional<DeveloperResponse> getDeveloperById(Long id);
    List<DeveloperResponse> getDeveloperBySkill(String skill);
    Optional<DeveloperResponse> createDeveloper(CreateDeveloperRequest request);
    Optional<DeveloperResponse> replaceDeveloper(Long id, UpdateDeveloperRequest request);
    Optional<DeveloperResponse> updateDeveloper(Long id, PatchDeveloperRequest request);
}
