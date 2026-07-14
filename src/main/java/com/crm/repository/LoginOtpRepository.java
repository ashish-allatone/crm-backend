package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.LoginOtp;
import com.crm.entity.User;

public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {

//    Optional<LoginOtp> findTopByUserOrderByCreatedAtDesc(User user);
//
//    void deleteByUser(User user);
    
//    List<LoginOtp> findByUser(User user);
    Optional<LoginOtp> findByUser(User user);

}