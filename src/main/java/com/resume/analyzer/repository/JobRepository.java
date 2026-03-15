package com.resume.analyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.resume.analyzer.model.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

}
