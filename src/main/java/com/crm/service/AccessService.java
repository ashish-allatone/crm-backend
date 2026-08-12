package com.crm.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.entity.User;
import com.crm.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final UserRepository userRepository;

    public User getLoggedInUser(Authentication authentication) {

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public boolean canAccessAllOrganizations(User user) {

        return isAdmin(user)
                || Boolean.TRUE.equals(user.getAllOrganizations());

    }


    // Admin check
    public boolean isAdmin(User user) {

        return user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin"));
    }

    // ✅ Sirf Test Result & Test Report modules ke liye
    public boolean canAccessAllTestModules(User user) {

        return isAdmin(user)
                || Boolean.TRUE.equals(user.getAllOrganizations());
    }

    // ✅ QC update ke liye
    public boolean canUpdateQc(User user) {

        return isAdmin(user)
                || Boolean.TRUE.equals(user.getAllOrganizations());
    }

    // Default organization
    public Long getOrganizationId(User user) {

        if (user.getOrganization() == null) {
            throw new RuntimeException("Organization not assigned to user");
        }

        return user.getOrganization().getId();
    }

    public void validateOrganization(User user) {

        if (user.getOrganization() == null) {
            throw new RuntimeException("Organization not assigned to user");
        }
    }
}