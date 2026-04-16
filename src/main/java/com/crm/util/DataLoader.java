package com.crm.util;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.crm.entity.Role;
import com.crm.entity.User;
import com.crm.repository.RoleRepository;
import com.crm.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 🔹 Create Admin Role
        Role adminRole = roleRepository.findByNameIgnoreCase("Admin")
            .orElseGet(() -> {
                Role r = new Role();
                r.setName("Admin");
                return roleRepository.save(r);
            });

        // 🔹 Create User Role
        roleRepository.findByNameIgnoreCase("User")
            .orElseGet(() -> {
                Role r = new Role();
                r.setName("User");
                return roleRepository.save(r);
            });

        // 🔥 Create Admin User (MOST IMPORTANT)
        userRepository.findByUsername("admin")
            .orElseGet(() -> {
                User u = new User();
                u.setUsername("admin");
                u.setPassword(passwordEncoder.encode("admin123"));
                u.setRoles(Set.of(adminRole));
                return userRepository.save(u);
            });
    }
}

//@Component
//@RequiredArgsConstructor
//public class DataLoader implements CommandLineRunner {
//
//    private final RoleRepository roleRepository;
//
////    @Override
////    public void run(String... args) {
////
////        List<String> roles = List.of("Admin", "User");
////
////        for (String r : roles) {
////            roleRepository.findByNameIgnoreCase(r)
////                .orElseGet(() -> roleRepository.save(new Role(null, r)));
////        }
////    }
//    @Override
//    public void run(String... args) {
//
//        List<String> roles = List.of("Admin", "User");
//
//        for (String r : roles) {
//
//            roleRepository.findByNameIgnoreCase(r)
//                .orElseGet(() -> {
//
//                    Role role = new Role();   // ✅ no constructor issue
//                    role.setName(r);
//
//                    return roleRepository.save(role);
//                });
//        }
//    }
//}
