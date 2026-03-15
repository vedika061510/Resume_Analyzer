package com.resume.analyzer.controller;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resume.analyzer.model.User;
import com.resume.analyzer.repository.JobRepository;
import com.resume.analyzer.repository.MatchHistoryRepository;
import com.resume.analyzer.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private MatchHistoryRepository matchHistoryRepository;

    @GetMapping("/stats")
    public Map<String, Object> getStats(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null || !"ADMIN".equals(user.getRole())) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("totalJobs", jobRepository.count());
        stats.put("totalMatches", matchHistoryRepository.count());

        return stats;
    }
}