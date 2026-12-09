package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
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
    /** Full replacement contract: same editable fields and validation as create; server fields are excluded. */
    public static class UpdateDeveloperRequest extends com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest { }
    /**
     * Partial update contract. Null values, whether omitted or explicitly supplied, are treated as unchanged.
     * To clear a collection, send an empty list; nullable scalar fields cannot currently be cleared with PATCH.
     */
    public static class PatchDeveloperRequest {
        @jakarta.validation.constraints.Size(min = 2, max = 100) private String name;
        @jakarta.validation.constraints.Email @jakarta.validation.constraints.Size(max = 100) private String email;
        private String phoneNumber;
        @jakarta.validation.constraints.Size(max = 2000) private String bio;
        private String city;
        private String githubUrl, linkedInUrl;
        @jakarta.validation.constraints.PositiveOrZero @jakarta.validation.constraints.Max(60) private Integer yearsOfExperience;
        private java.util.List<String> skills;
        public String getName(){return name;} public void setName(String v){name=v;}
        public String getEmail(){return email;} public void setEmail(String v){email=v;}
        public String getPhoneNumber(){return phoneNumber;} public void setPhoneNumber(String v){phoneNumber=v;}
        public String getBio(){return bio;} public void setBio(String v){bio=v;}
        public String getCity(){return city;} public void setCity(String v){city=v;}
        public String getGithubUrl(){return githubUrl;} public void setGithubUrl(String v){githubUrl=v;}
        public String getLinkedInUrl(){return linkedInUrl;} public void setLinkedInUrl(String v){linkedInUrl=v;}
        public Integer getYearsOfExperience(){return yearsOfExperience;} public void setYearsOfExperience(Integer v){yearsOfExperience=v;}
        public java.util.List<String> getSkills(){return skills;} public void setSkills(java.util.List<String> v){skills=v;}
    }
    public record DeveloperResponse(Long id, String name, String email, String phoneNumber, String bio,
            String city, java.util.List<String> skills, String linkedInUrl, String githubUrl,
            Double yearsOfExperience, java.time.LocalDateTime createdAt, java.time.LocalDateTime updatedAt) {
        static DeveloperResponse from(Developer d) { return new DeveloperResponse(d.getId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(), d.getCity(), d.getSkills().stream().map(com.devconnect.DevConnect.model.Skill::getName).toList(), d.getLinkedInURL(), d.getGithubInURL(), d.getYearsOfExperience(), d.getCreatedAt(), d.getUpdatedAt()); }
    }
    private final DeveloperService developerService;
    public DeveloperController(DeveloperService developerService) { this.developerService = developerService; }

    @GetMapping
    public List<DeveloperResponse> getAllDevelopers() {
        return developerService.getAllDevelopers().stream().map(DeveloperResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id).map(d -> ResponseEntity.ok(DeveloperResponse.from(d)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<DeveloperResponse> getDevelopersBySkill(@RequestParam String skill) {
        return developerService.getDeveloperBySkill(skill).stream().map(DeveloperResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(@Valid @RequestBody CreateDeveloperRequest request) {
        Developer created = developerService.createDeveloper(request);
        if (created == null) return ResponseEntity.status(HttpStatus.CONFLICT).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(DeveloperResponse.from(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequest request) {
        Optional<Developer> updated;
        try { updated = developerService.replaceDeveloper(id, request); }
        catch (DuplicateDeveloperException e) { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }
        if (updated.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(DeveloperResponse.from(updated.get()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequest request) {
        try { return developerService.updateDeveloper(id, request).map(d -> ResponseEntity.ok(DeveloperResponse.from(d)))
                .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (DuplicateDeveloperException e) { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }
    }
}
