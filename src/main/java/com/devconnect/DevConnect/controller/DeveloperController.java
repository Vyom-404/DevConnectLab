package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.DeveloperService.DuplicateDeveloperException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService developerService;
    public DeveloperController(DeveloperService developerService) { this.developerService = developerService; }

    @GetMapping
    public List<DeveloperResponse> getAllDevelopers() { return developerService.getAllDevelopers(); }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<DeveloperResponse> getDevelopersBySkill(@RequestParam String skill) {
        return developerService.getDeveloperBySkill(skill);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(@Valid @RequestBody CreateDeveloperRequest request) {
        return developerService.createDeveloper(request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequest request) {
        Optional<DeveloperResponse> updated;
        try { updated = developerService.replaceDeveloper(id, request); }
        catch (DuplicateDeveloperException e) { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }
        if (updated.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated.get());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequest request) {
        try { return developerService.updateDeveloper(id, request).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (DuplicateDeveloperException e) { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }
    }
}
