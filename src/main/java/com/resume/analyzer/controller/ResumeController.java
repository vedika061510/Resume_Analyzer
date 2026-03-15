package com.resume.analyzer.controller;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

import com.resume.analyzer.model.Job;
import com.resume.analyzer.model.Resume;
import com.resume.analyzer.model.MatchHistory;
import com.resume.analyzer.model.User;

import com.resume.analyzer.repository.JobRepository;
import com.resume.analyzer.repository.MatchHistoryRepository;
import com.resume.analyzer.repository.ResumeRepository;
import com.resume.analyzer.service.MatchingService;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private MatchHistoryRepository matchHistoryRepository;

    // ==============================
    // CHECK MATCH WITH SINGLE JOB
    // ==============================
    @PostMapping("/check/{jobId}")
    public Map<String, Object> checkMatch(@PathVariable Long jobId,
                                          @RequestBody Resume resume,
                                          HttpSession session) {

        Job job = jobRepository.findById(jobId).orElse(null);

        if (job == null) {
            return Map.of("message", "Job not found");
        }

        Map<String, Object> result =
                matchingService.calculateMatch(resume.getSkills(),
                                               job.getRequiredSkills());

        resume.setMatchPercentage((Double) result.get("matchPercentage"));
        resumeRepository.save(resume);

        result.put("resumeId", resume.getId());
        result.put("jobTitle", job.getTitle());

        // Add suggestion
        List<String> missingSkills =
                (List<String>) result.get("missingSkills");

        if (!missingSkills.isEmpty()) {
            result.put("suggestion",
                    "You should learn " + missingSkills +
                    " to improve your job match.");
        }

        // Save history for logged in user
        User user = (User) session.getAttribute("user");

        if (user != null) {
            MatchHistory history = new MatchHistory();
            history.setJobTitle(job.getTitle());
            history.setMatchPercentage((Double) result.get("matchPercentage"));
            history.setUserEmail(user.getEmail());
            matchHistoryRepository.save(history);
        }

        return result;
    }

    // ==============================
    // RECOMMEND ALL JOBS
    // ==============================
    @PostMapping("/recommend")
    public List<Map<String, Object>> recommendJob(@RequestBody Resume resume,
                                                  HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return new ArrayList<>();
        }

        List<Job> jobs = jobRepository.findAll();
        List<Map<String, Object>> results = new ArrayList<>();

        for (Job job : jobs) {

            Map<String, Object> result =
                    matchingService.calculateMatch(resume.getSkills(),
                                                   job.getRequiredSkills());

            Map<String, Object> jobResult = new HashMap<>();
            jobResult.put("jobTitle", job.getTitle());
            jobResult.put("matchPercentage", result.get("matchPercentage"));
            jobResult.put("missingSkills", result.get("missingSkills"));

            results.add(jobResult);
        }

        // Sort by best match
        results.sort((a, b) ->
                Double.compare(
                        (Double) b.get("matchPercentage"),
                        (Double) a.get("matchPercentage")
                )
        );

        // Save only TOP match
        if (!results.isEmpty()) {
            Map<String, Object> topJob = results.get(0);

            MatchHistory history = new MatchHistory();
            history.setJobTitle((String) topJob.get("jobTitle"));
            history.setMatchPercentage(
                    (Double) topJob.get("matchPercentage")
            );
            history.setUserEmail(user.getEmail());

            matchHistoryRepository.save(history);
        }

        return results;
    }

    // ==============================
    // MATCH HISTORY
    // ==============================
    @GetMapping("/history")
    public List<MatchHistory> getHistory(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return new ArrayList<>();
        }

        return matchHistoryRepository
                .findByUserEmail(user.getEmail());
    }

    // ==============================
    // UPLOAD RESUME PDF
    // ==============================
    @PostMapping("/upload")
    public List<Map<String, Object>> uploadResume(
            @RequestParam("file") MultipartFile file,
            HttpSession session) throws Exception {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return new ArrayList<>();
        }

        String text;

        // Safe PDF handling
        try (PDDocument document =
                     PDDocument.load(file.getInputStream())) {

            PDFTextStripper pdfStripper =
                    new PDFTextStripper();
            text = pdfStripper.getText(document);
            
        }

        String[] skillList = {
        	    "Java","Spring","Spring Boot","Hibernate",
        	    "SQL","MySQL","PostgreSQL","MongoDB",

        	    "Python","C","C++","JavaScript","TypeScript",

        	    "HTML","CSS","Bootstrap","React","Angular","Vue",

        	    "Node.js","Express","REST API","GraphQL",

        	    "AWS","Docker","Kubernetes","Jenkins","Git","GitHub",

        	    "Machine Learning","Deep Learning","TensorFlow",
        	    "PyTorch","Pandas","NumPy","Scikit-learn",

        	    "Data Structures","Algorithms","OOP","Microservices"
        	};

        
        List<String> foundSkills = new ArrayList<>();

        String resumeText = text.toLowerCase();

        for (String skill : skillList) {

            String skillLower = skill.toLowerCase();

            if(resumeText.matches(".*\\b" + skillLower + "\\b.*")){
                foundSkills.add(skill);
            }
        }
        List<String> suggestions = new ArrayList<>();

        if(foundSkills.size() < 5){
            suggestions.add("Add more technical skills in resume.");
        }

        if(!text.toLowerCase().contains("project")){
            suggestions.add("Include project experience.");
        }

        if(!text.toLowerCase().contains("education")){
            suggestions.add("Add education details.");
        }

        if(text.length() < 800){
            suggestions.add("Resume is too short. Add more details.");
        }

        Set<String> uniqueSkills = new HashSet<>(foundSkills);
        foundSkills = new ArrayList<>(uniqueSkills);
        System.out.println("Detected Skills: " + foundSkills);
        int resumeScore = foundSkills.size() * 5;

        if(resumeScore > 100){
            resumeScore = 100;
        }

        String extractedSkills = "";

        if(!foundSkills.isEmpty()){
            extractedSkills = String.join(",", foundSkills);
            
        }
        

        List<Job> jobs = jobRepository.findAll();
        List<Map<String, Object>> results = new ArrayList<>();

        for (Job job : jobs) {
        	
        	System.out.println("Checking Job: " + job.getTitle());
            System.out.println("Job Required Skills: " + job.getRequiredSkills());

            Map<String, Object> result =
                    matchingService.calculateMatch(
                            extractedSkills,
                            job.getRequiredSkills()
                    );

            Map<String, Object> jobResult = new HashMap<>();

            jobResult.put("jobTitle", job.getTitle());
            jobResult.put("matchPercentage", (Double) result.get("matchPercentage"));
            jobResult.put("missingSkills", result.get("missingSkills"));
            jobResult.put("resumeScore", resumeScore);
            jobResult.put("skills", foundSkills);
            jobResult.put("suggestions", suggestions);

            List<String> missingSkills =
                    (List<String>) result.get("missingSkills");

            // Build roadmap
            if (missingSkills != null && !missingSkills.isEmpty()) {

                List<String> roadmap = new ArrayList<>();

                for (String skill : missingSkills) {

                    switch (skill.toLowerCase()) {

                        case "java":
                            roadmap.add("Learn Java OOP concepts");
                            roadmap.add("Practice Java coding problems");
                            break;

                        case "spring":
                            roadmap.add("Learn Spring Boot and REST APIs");
                            roadmap.add("Build a CRUD project using Spring Boot");
                            break;

                        case "sql":
                            roadmap.add("Learn SQL joins and queries");
                            roadmap.add("Practice database design");
                            break;

                        case "python":
                            roadmap.add("Learn Python basics and data structures");
                            roadmap.add("Practice automation scripts");
                            break;

                        case "html":
                        case "css":
                            roadmap.add("Learn responsive web design");
                            roadmap.add("Build frontend projects");
                            break;

                        default:
                            roadmap.add("Improve skill: " + skill);
                    }
                }

                jobResult.put("roadmap", roadmap);
            }

            results.add(jobResult);
        }

        // Sort by best match
        results.sort((a, b) ->
                Double.compare(
                        (Double) b.get("matchPercentage"),
                        (Double) a.get("matchPercentage")
                )
        );
        if(results.size() > 3){
            results = results.subList(0,3);
        }

        // Save only TOP match
        if (!results.isEmpty()) {
            Map<String, Object> topJob = results.get(0);

            MatchHistory history = new MatchHistory();
            history.setJobTitle((String) topJob.get("jobTitle"));
            history.setMatchPercentage(
                    (Double) topJob.get("matchPercentage")
            );
            history.setUserEmail(user.getEmail());

            matchHistoryRepository.save(history);
        }

        return results;
    }

    // ==============================
    // DOWNLOAD CAREER REPORT
    // ==============================
    @GetMapping("/report")
    public void downloadReport(HttpSession session,
                               HttpServletResponse response)
            throws Exception {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.setStatus(
                    HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        List<MatchHistory> history =
                matchHistoryRepository
                        .findByUserEmail(user.getEmail());

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Career_Report.pdf"
        );

        PdfWriter writer =
                new PdfWriter(response.getOutputStream());

        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph(
                "AI Resume Career Report"
        ));
        document.add(new Paragraph(
                "User: " + user.getEmail()
        ));
        document.add(new Paragraph(" "));

        for (MatchHistory h : history) {
            document.add(new Paragraph(
                    "Job: " + h.getJobTitle()
            ));
            document.add(new Paragraph(
                    "Match: " + h.getMatchPercentage() + "%"
            ));
            document.add(new Paragraph(" "));
        }

        document.close();
    }
}