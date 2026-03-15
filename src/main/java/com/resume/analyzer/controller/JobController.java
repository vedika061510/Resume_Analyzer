package com.resume.analyzer.controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.resume.analyzer.model.Job;
import com.resume.analyzer.model.User;
import com.resume.analyzer.repository.JobRepository;

import jakarta.servlet.http.HttpSession;

import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @PostMapping("/add")
    public Map<String, Object> addJob(@RequestBody Job job,
                                      HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        User user = (User) session.getAttribute("user");

        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.put("message", "Access denied. Only ADMIN can add jobs.");
            return response;
        }

        jobRepository.save(job);
        response.put("message", "Job added successfully");

        return response;
    }

    @GetMapping("/all")
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }
    
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteJob(@PathVariable Long id,
                                         HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        User user = (User) session.getAttribute("user");

        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.put("message", "Access denied");
            return response;
        }

        jobRepository.deleteById(id);
        response.put("message", "Job deleted successfully");

        return response;
    }


}
