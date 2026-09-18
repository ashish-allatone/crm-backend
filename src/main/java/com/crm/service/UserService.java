package com.crm.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.crm.dpdp.service.DpdpIntegrationService;
import com.crm.dto.ChangePasswordRequest;
import com.crm.dto.DpdpConsentRequest;
import com.crm.dto.DpdpPrivacyNoticeResponse;
import com.crm.dto.UserRequest;
import com.crm.entity.Organization;
import com.crm.entity.Role;
import com.crm.entity.User;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.RoleRepository;
import com.crm.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
public class UserService {
	
	private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrganizationRepository organizationRepository;
    private final DpdpIntegrationService dpdpIntegrationService;

    public User createUser(UserRequest req) {

        User user = new User();

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setEmployeeNo(req.getEmployeeNo());
        user.setMobile(req.getMobile());
        user.setGender(req.getGender());
        user.setAddress(req.getAddress());

        // DOB
        if (req.getDob() != null && !req.getDob().isEmpty()) {
            user.setDob(LocalDate.parse(req.getDob()));
        }

        if (req.getPassword() != null && !req.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        
//        if (Boolean.TRUE.equals(req.getAllOrganizations())) {
//
//            // User can access all organizations
//            user.setAllOrganizations(true);
//
//            // Default organization bhi save rahega
//            Organization organization =
//                    organizationRepository.findById(req.getOrganizationId())
//                            .orElseThrow(() -> new RuntimeException("Organization not found"));
//
//            user.setOrganization(organization);
//
//        } else {
//
//            user.setAllOrganizations(false);
//
//            Organization organization =
//                    organizationRepository.findById(req.getOrganizationId())
//                            .orElseThrow(() -> new RuntimeException("Organization not found"));
//
//            user.setOrganization(organization);
//        }
//        // 🔥 ROLE LOGIC (IMPORTANT)
//        Role role = roleRepository.findByNameIgnoreCase(req.getRoleName())
//        	    .orElseThrow(() -> new RuntimeException("Role not found: " + req.getRoleName()));
//
////        user.setRoles(Set.of(role));
//        Set<Role> roles = new HashSet<>();
//        roles.add(role);
//        user.setRoles(roles); 
        
     // =====================================================
     // GET ROLE
     // =====================================================

     Role role = roleRepository.findByNameIgnoreCase(req.getRoleName())
             .orElseThrow(() ->
                     new RuntimeException("Role not found: " + req.getRoleName()));

     boolean isAdmin = role.getName().equalsIgnoreCase("Admin");


     // =====================================================
     // ORGANIZATION
     // =====================================================

     Organization organization =
             organizationRepository.findById(req.getOrganizationId())
                     .orElseThrow(() ->
                             new RuntimeException("Organization not found"));

     user.setOrganization(organization);


     // =====================================================
     // ORGANIZATION ACCESS
     // =====================================================

     if (isAdmin) {

         // Admin always gets all organizations
         user.setAllOrganizations(true);

     } else {

         // Other roles depend on toggle
         user.setAllOrganizations(
                 Boolean.TRUE.equals(req.getAllOrganizations())
         );
     }


     // =====================================================
     // ROLE
     // =====================================================

     Set<Role> roles = new HashSet<>();
     roles.add(role);
     user.setRoles(roles);

        User saved = userRepository.save(user);
        DpdpPrivacyNoticeResponse notice =
                dpdpIntegrationService.getLatestPrivacyNotice();

        DpdpConsentRequest consent =
                new DpdpConsentRequest();

        consent.setSourceApplication("CRM");

        consent.setEntityType("USER");

        consent.setEntityId(saved.getId());

        consent.setEntityName(
                saved.getFirstName() + " " + saved.getLastName());

        consent.setEmail(saved.getEmail());

        consent.setMobile(saved.getMobile());

        consent.setPurposeCode(
                "USER_REGISTRATION");

        consent.setPrivacyNoticeVersion(
                notice.getVersion());
        
        consent.setPrivacyNoticeId(
                notice.getId());

        consent.setPrivacyNoticeTitle(
                notice.getTitle());

        consent.setPrivacyNoticePublishedAt(
                notice.getPublishedAt());

        consent.setConsentMethod(
                "SYSTEM_API");

        consent.setConsentSource(
                "CRM");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String acceptedBy = authentication != null
                ? authentication.getName()
                : "SYSTEM";

        consent.setAcceptedBy(acceptedBy);

        consent.setConsentGiven(true);

        consent.setRemarks(
                "Consent captured during user registration.");

        dpdpIntegrationService.saveConsent(consent);

        return saved;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    public User updateUser(Long id, UserRequest req) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(req.getFirstName()); 
        user.setLastName(req.getLastName()); 
        user.setUsername(req.getUsername());  
        user.setEmail(req.getEmail());
        user.setEmployeeNo(req.getEmployeeNo());
        user.setMobile(req.getMobile());
        user.setGender(req.getGender());  
        user.setAddress(req.getAddress());
        user.setDob(req.getDob() != null ? LocalDate.parse(req.getDob()) : null);

        // Role update
//        Role role = roleRepository.findByNameIgnoreCase(req.getRoleName())
//        	    .orElseThrow(() -> new RuntimeException("Role not found: " + req.getRoleName()));
//
////        user.setRoles(Set.of(role));
//        Set<Role> roles = new HashSet<>();
//        roles.add(role);
//        user.setRoles(roles); 
//        
//        if (Boolean.TRUE.equals(req.getAllOrganizations())) {
//
//            user.setAllOrganizations(true);
//
//            Organization organization =
//                    organizationRepository.findById(req.getOrganizationId())
//                            .orElseThrow(() -> new RuntimeException("Organization not found"));
//
//            user.setOrganization(organization);
//
//        } else {
//
//            user.setAllOrganizations(false);
//
//            Organization organization =
//                    organizationRepository.findById(req.getOrganizationId())
//                            .orElseThrow(() -> new RuntimeException("Organization not found"));
//
//            user.setOrganization(organization);
//        }
        
     // =====================================================
     // GET ROLE
     // =====================================================

     Role role = roleRepository.findByNameIgnoreCase(req.getRoleName())
             .orElseThrow(() ->
                     new RuntimeException("Role not found: " + req.getRoleName()));

     boolean isAdmin = role.getName().equalsIgnoreCase("Admin");


     // =====================================================
     // ORGANIZATION
     // =====================================================

     Organization organization =
             organizationRepository.findById(req.getOrganizationId())
                     .orElseThrow(() ->
                             new RuntimeException("Organization not found"));

     user.setOrganization(organization);


     // =====================================================
     // ORGANIZATION ACCESS
     // =====================================================

     if (isAdmin) {

         user.setAllOrganizations(true);

     } else {

         user.setAllOrganizations(
                 Boolean.TRUE.equals(req.getAllOrganizations())
         );
     }


     // =====================================================
     // ROLE
     // =====================================================

     Set<Role> roles = new HashSet<>();
     roles.add(role);
     user.setRoles(roles);

        return userRepository.save(user);
    }
    
    public String changePassword(Long id, ChangePasswordRequest req) {

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ ENCODE PASSWORD
        user.setPassword(passwordEncoder.encode(req.getPassword()));

        userRepository.save(user);

        return "Password updated successfully";
    }
    public User toggleStatus(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(!user.getStatus());

        return userRepository.save(user);
    }
    public Page<User> getUsers(int page, int size, String search) {

        Pageable pageable = PageRequest.of(page, size);

        if (search == null || search.isEmpty()) {
            return userRepository.findAll(pageable);
        }

        return userRepository.searchUsers(search, pageable);
    }
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
    }
    public User updateByUsername(String username, UserRequest req) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setGender(req.getGender());
        user.setAddress(req.getAddress());

        if (req.getDob() != null && !req.getDob().isEmpty()) {
            user.setDob(LocalDate.parse(req.getDob()));
        }

        return userRepository.save(user);
    }
    public String changePasswordByUsername(String username, ChangePasswordRequest req) {

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(req.getPassword()));

        userRepository.save(user);

        return "Password updated successfully";
    }
}
