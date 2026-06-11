package com.crm.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.RolePermissionRequest;
import com.crm.entity.Permission;
import com.crm.entity.Role;
import com.crm.entity.User;
import com.crm.repository.PermissionRepository;
import com.crm.repository.RoleRepository;
import com.crm.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service("permissionService")
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository repo;
    private final RoleRepository roleRepo;
    private final UserRepository userRepository;

    public void savePermissions(RolePermissionRequest req,Authentication auth) {
    	
    	 if (!hasPermission(auth, "Roles", "EDIT")) {
    	        throw new RuntimeException("You are not allowed to change permissions");
    	    }

        Role role = roleRepo.findById(req.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        // 🔥 delete old permissions
        repo.deleteAll(repo.findByRoleId(role.getId()));

        // 🔥 save new permissions
        List<Permission> list = req.getPermissions().stream().map(p -> {
            Permission per = new Permission();
            per.setModule(p.getModule());
            per.setCanView(p.getCanView());
            per.setCanAdd(p.getCanAdd());
            per.setCanEdit(p.getCanEdit());
            per.setRole(role);
            return per;
        }).toList();

        repo.saveAll(list);
    }

//    public List<Permission> getByRole(Long roleId) {
//        return repo.findByRoleId(roleId);
//    }
//    public List<Permission> getByRole(Long roleId) {
//
//        List<Permission> list = repo.findByRoleId(roleId);
//
//        // 🔥 agar empty hai toh default modules bhejo
//        if (list.isEmpty()) {
//
//            List<String> modules = List.of(
//                "Dashboard",
//                "Test Master",
//                "Organization",
//                "Insurance",
//                "Service Provider",
//                "Currency",
//                "Users",
//                "Roles",
//                "Patients",
//                "Appointment",
//                "Test Result",
//                "Test Report",
//                "Invoice"
//            );
//
//            return modules.stream().map(m -> {
//                Permission p = new Permission();
//                p.setId(null); // no DB id yet
//                p.setModule(m);
//                p.setCanView(false);
//                p.setCanAdd(false);
//                p.setCanEdit(false);
//                return p;
//            }).toList();
//        }
//
//        return list;
//    }
    public List<Permission> getByRole(Long roleId) {

        List<Permission> list = repo.findByRoleId(roleId);

        List<String> modules = List.of(
            "Dashboard",
            "Test Master",
            "Organization",
            "Insurance",
            "Service Provider",
            "Diagnostic Center",
            "Currency",
            "Users",
            "Roles",
            "Patients",
            "Appointment",
            "Test Result",
            "Test Report",
            "Invoice"
        );

        // 🔥 existing permissions ko map me daalo
        Map<String, Permission> map = list.stream()
            .collect(Collectors.toMap(Permission::getModule, p -> p));

        // 🔥 merge karo (MOST IMPORTANT)
        return modules.stream().map(m -> {

            if (map.containsKey(m)) {
                return map.get(m); // existing permission
            }

            // new module → default false
            Permission p = new Permission();
            p.setId(null);
            p.setModule(m);
            p.setCanView(false);
            p.setCanAdd(false);
            p.setCanEdit(false);

            return p;

        }).toList();
    }
    
    public boolean hasPermission(Authentication auth, String module, String action) {

        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        for (Role role : user.getRoles()) {
        	 // 🔥 ADMIN BYPASS
            if (role.getName().equalsIgnoreCase("Admin")) {
                return true;
            }

            List<Permission> perms = repo.findByRoleId(role.getId());

            for (Permission p : perms) {

                if (p.getModule().equalsIgnoreCase(module)) {

                    switch (action) {
                        case "VIEW": return Boolean.TRUE.equals(p.getCanView());
                        case "ADD": return Boolean.TRUE.equals(p.getCanAdd());
                        case "EDIT": return Boolean.TRUE.equals(p.getCanEdit());
                    }
                }
            }
        }

        return false;
    }
}
