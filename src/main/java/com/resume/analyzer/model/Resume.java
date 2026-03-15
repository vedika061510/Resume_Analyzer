package com.resume.analyzer.model;

import jakarta.persistence.*;

@Entity
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String skills;  // comma separated

    private double matchPercentage;

    // Getters and Setters

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getSkills() { return skills; }

    public void setSkills(String skills) { this.skills = skills; }

    public double getMatchPercentage() { return matchPercentage; }

    public void setMatchPercentage(double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
}
