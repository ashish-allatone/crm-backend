package com.crm.repository;

import java.util.Optional;

import org.springframework.data.domain.Page; 
import org.springframework.data.domain.Pageable; 
import org.springframework.data.repository.query.Param; 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.crm.entity.Role;
import com.crm.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	
	Optional<User> findByUsername(String username);
	
	
	@Query("""
    	    SELECT u FROM User u
    	    WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
    	       OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
    	       OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
    	""")
    	Page<User> searchUsers(@Param("search") String search, Pageable pageable);
} 


