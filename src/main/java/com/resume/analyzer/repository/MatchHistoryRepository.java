package com.resume.analyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.resume.analyzer.model.MatchHistory;

import java.util.List;

public interface MatchHistoryRepository 
        extends JpaRepository<MatchHistory, Long> {

    List<MatchHistory> findByUserEmail(String userEmail);
}
