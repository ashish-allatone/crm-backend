package com.crm.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.crm.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
	Optional<Role> findByNameIgnoreCase(String name);
    
}
