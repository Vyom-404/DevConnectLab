package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Null values (omitted or explicit) leave fields unchanged. Empty skills clears the collection. */
public class PatchDeveloperRequest {
    @Size(min = 2, max = 100) private String name;
    @Email @Size(max = 100) private String email;
    @Pattern(regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$") private String phoneNumber;
    @Size(max = 2000) private String bio;
    private String city;
    private String githubUrl;
    private String linkedInUrl;
    @PositiveOrZero @Max(60) private Integer yearsOfExperience;
    private List<String> skills;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
