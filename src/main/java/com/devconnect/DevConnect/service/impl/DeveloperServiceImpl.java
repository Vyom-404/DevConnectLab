package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.PatchDeveloperRequest;
import com.devconnect.DevConnect.controller.DeveloperController.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.DeveloperService.DuplicateDeveloperException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final EntityManager entityManager;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, EntityManager entityManager) {
        this.developerRepository = developerRepository;
        this.entityManager = entityManager;
    }

    public List<Developer> getAllDevelopers() { return developerRepository.findAll(); }
    public Optional<Developer> getDeveloperById(Long id) { return developerRepository.findById(id); }
    public List<Developer> getDeveloperBySkill(String skill) { return developerRepository.getDeveloperBySkill(skill); }

    @Transactional
    public Developer createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.findByEmail(request.getEmail()).isPresent()
                || developerRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) return null;
        Developer developer = new Developer();
        developer.setName(request.getName()); developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber()); developer.setBio(request.getBio());
        developer.setCity(request.getCity()); developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl()); developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(resolveSkills(request.getSkills()));
        return developerRepository.save(developer);
    }

    @Transactional
    public Optional<Developer> replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Optional<Developer> found = developerRepository.findById(id);
        if (found.isEmpty()) return Optional.empty();
        Developer d = found.get();
        if (duplicateEmail(request.getEmail(), id) || duplicatePhone(request.getPhoneNumber(), id)) throw new DuplicateDeveloperException();
        d.setName(request.getName()); d.setEmail(request.getEmail()); d.setPhoneNumber(request.getPhoneNumber());
        d.setBio(request.getBio()); d.setCity(request.getCity());
        d.setYearsOfExperience(request.getYearsOfExperience() == null ? null : request.getYearsOfExperience().doubleValue());
        d.setGithubInURL(request.getGithubUrl()); d.setLinkedInURL(request.getLinkedInUrl());
        d.setSkills(resolveSkills(request.getSkills()));
        return Optional.of(developerRepository.save(d));
    }

    @Transactional
    public Optional<Developer> updateDeveloper(Long id, PatchDeveloperRequest request) {
        Optional<Developer> found = developerRepository.findById(id);
        if (found.isEmpty()) return Optional.empty();
        Developer d = found.get();
        if (request.getEmail() != null && duplicateEmail(request.getEmail(), id)
                || request.getPhoneNumber() != null && duplicatePhone(request.getPhoneNumber(), id)) throw new DuplicateDeveloperException();
        if (request.getName() != null) d.setName(request.getName());
        if (request.getEmail() != null) d.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) d.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) d.setBio(request.getBio());
        if (request.getCity() != null) d.setCity(request.getCity());
        if (request.getYearsOfExperience() != null) d.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        if (request.getGithubUrl() != null) d.setGithubInURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) d.setLinkedInURL(request.getLinkedInUrl());
        if (request.getSkills() != null) d.setSkills(resolveSkills(request.getSkills()));
        return Optional.of(developerRepository.save(d));
    }

    private boolean duplicateEmail(String email, Long id) { return developerRepository.findByEmail(email).filter(d -> !d.getId().equals(id)).isPresent(); }
    private boolean duplicatePhone(String phone, Long id) { return developerRepository.findByPhoneNumber(phone).filter(d -> !d.getId().equals(id)).isPresent(); }

    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) return List.of();
        return names.stream().filter(n -> n != null && !n.isBlank()).distinct().map(name ->
                entityManager.createQuery("select s from Skill s where lower(s.name)=lower(:name)", Skill.class).setParameter("name", name).getResultStream().findFirst().orElseGet(() -> entityManager.merge(skill(name)))).toList();
    }
    private Skill skill(String name) {
        return new Skill(name);
    }
}
