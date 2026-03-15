package com.resume.analyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.resume.analyzer.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	User findByEmail(String email);
	
}
