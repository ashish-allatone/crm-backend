package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.ServiceProviderUser;

public interface ServiceProviderUserRepository extends JpaRepository<ServiceProviderUser, Long> {
}