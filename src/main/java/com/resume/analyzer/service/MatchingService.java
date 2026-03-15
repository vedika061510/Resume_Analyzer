package com.resume.analyzer.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchingService {

    public Map<String, Object> calculateMatch(String resumeSkills, String jobSkills) {

        // Split skills into sets
        Set<String> resumeSkillSet = new HashSet<>();
        Set<String> jobSkillSet = new HashSet<>();

        if (resumeSkills != null) {
            for (String skill : resumeSkills.split(",")) {
                resumeSkillSet.add(skill.trim().toLowerCase());
            }
        }

        if (jobSkills != null) {
            for (String skill : jobSkills.split(",")) {
                jobSkillSet.add(skill.trim().toLowerCase());
            }
        }

        List<String> missingSkills = new ArrayList<>();
        int matchCount = 0;

        for (String skill : jobSkillSet) {

            if (resumeSkillSet.contains(skill)) {
                matchCount++;
            } else {
                missingSkills.add(skill);
            }
        }

        double percentage = 0;

        if (!jobSkillSet.isEmpty()) {
            percentage = ((double) matchCount / jobSkillSet.size()) * 100;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("matchPercentage", percentage);
        result.put("missingSkills", missingSkills);

        return result;
    }
}