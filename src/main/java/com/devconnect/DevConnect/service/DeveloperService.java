package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.PatchDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import java.util.List;
import java.util.Optional;

public interface DeveloperService {
    class DuplicateDeveloperException extends RuntimeException { }

    List<Developer> getAllDevelopers();
    Optional<Developer> getDeveloperById(Long id);
    List<Developer> getDeveloperBySkill(String skill);
    Developer createDeveloper(CreateDeveloperRequest request);
    Optional<Developer> replaceDeveloper(Long id, UpdateDeveloperRequest request);
    Optional<Developer> updateDeveloper(Long id, PatchDeveloperRequest request);
}
