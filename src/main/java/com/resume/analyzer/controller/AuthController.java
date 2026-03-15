package com.resume.analyzer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.resume.analyzer.model.User;
import com.resume.analyzer.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // REGISTER
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {

        Map<String, Object> response = new HashMap<>();

        User existing = userRepository.findByEmail(user.getEmail());

        if (existing != null) {
            response.put("message", "Email already registered");
            return response;
        }

        // Encrypt password
        String encodedPassword = passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);
        user.setRole("USER");

        userRepository.save(user);

        response.put("message", "Registration successful");

        return response;
    }


    // LOGIN
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User loginUser,
                                     HttpSession session) {

        Map<String, String> response = new HashMap<>();

        User user = userRepository.findByEmail(loginUser.getEmail());

        if (user == null) {
            response.put("message", "Invalid credentials");
            return response;
        }

        // Compare encrypted password
        if (!passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            response.put("message", "Invalid credentials");
            return response;
        }

        session.setAttribute("user", user);

        response.put("message", "Login successful");
        response.put("role", user.getRole());

        return response;
    }


    // LOGOUT
    @PostMapping("/logout")
    public Map<String,String> logout(HttpSession session){

        session.invalidate();

        Map<String,String> response = new HashMap<>();
        response.put("message","Logged out successfully");

        return response;
    }
}