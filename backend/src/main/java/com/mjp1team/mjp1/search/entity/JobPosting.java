package com.mjp1team.mjp1.search.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String title;
    private String requiredSkills;
    private Integer careerYears;
    private String location;
    private LocalDate deadline;

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getTitle() {
        return title;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public Integer getCareerYears() {
        return careerYears;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDeadline() {
        return deadline;
    }
}