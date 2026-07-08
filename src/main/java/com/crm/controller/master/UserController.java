package com.crm.controller.master;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.ChangePasswordRequest;
import com.crm.dto.UserRequest;
import com.crm.entity.Role;
import com.crm.entity.User;
import com.crm.repository.RoleRepository;
import com.crm.repository.UserRepository;
import com.crm.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

//    @PreAuthorize("hasAuthority('Admin')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'ADD')")
    @PostMapping
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody UserRequest req) {
        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("User created successfully")
                .data(userService.createUser(req))
                .build());
    }
    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'VIEW')")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.<List<User>>builder()
                .success(true)
                .message("User list fetched")
                .data(userService.getAllUsers())
                .build());
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'EDIT')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable Long id,
            @RequestBody UserRequest req,
            Authentication auth
    ) {

        String username = auth.getName();
        User loggedInUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!loggedInUser.getRoles().stream().anyMatch(r -> r.getName().equalsIgnoreCase("Admin"))
                && !loggedInUser.getId().equals(id)) {

            throw new RuntimeException("You can only update your own profile");
        }

        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("User updated successfully")
                .data(userService.updateUser(id, req))
                .build());
    }
   
//    @PreAuthorize("hasAuthority('Admin')")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'EDIT')")
//    @PutMapping("/{id}/change-password")
//    public ResponseEntity<ApiResponse<String>> changePassword(
//            @PathVariable Long id,
//            @RequestBody ChangePasswordRequest req
//    ) {
//        return ResponseEntity.ok(ApiResponse.<String>builder()
//                .success(true)
//                .message("Password updated successfully")
//                .data(userService.changePassword(id, req))
//                .build());
//    }
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'EDIT')")
    @PutMapping("/{id}/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordRequest req,
            Authentication auth
    ) {

        String username = auth.getName();

        User loggedInUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = loggedInUser.getRoles()
                .stream()
                .anyMatch(r -> r.getName().equalsIgnoreCase("Admin"));

        if (!isAdmin && !loggedInUser.getId().equals(id)) {
            throw new RuntimeException("You can only change your own password");
        }

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Password updated successfully")
                .data(userService.changePassword(id, req))
                .build());
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'EDIT')")
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<User>> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("User status updated successfully")
                .data(userService.toggleStatus(id))
                .build());
    }

    @PreAuthorize("hasAuthority('Admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("User deleted successfully")
                .data("Deleted")
                .build());
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Users', 'VIEW')")
    @GetMapping
    public ResponseEntity<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search
    ) {
        return ResponseEntity.ok(userService.getUsers(page, size, search));
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Roles', 'VIEW')")
    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<Role>>> getAll() {
        return ResponseEntity.ok(
            ApiResponse.<List<Role>>builder()
                .success(true)
                .message("Roles fetched")
                .data(roleRepository.findAll())
                .build()
        );
    }
//    public List<Role> getRoles() {
//        return roleRepository.findAll();
//    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();

        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("Current user fetched")
                .data(userService.getByUsername(username))
                .build());
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<User>> updateMyProfile(
            Authentication authentication,
            @RequestBody UserRequest req
    ) {
        String username = authentication.getName();

        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("Profile updated successfully")
                .data(userService.updateByUsername(username, req))
                .build());
    }

//    @PreAuthorize("hasAnyAuthority('Admin','User')")
    @PutMapping("/me/change-password")
    public ResponseEntity<ApiResponse<String>> changeMyPassword(
            Authentication authentication,
            @RequestBody ChangePasswordRequest req
    ) {
        String username = authentication.getName();

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Password updated successfully")
                .data(userService.changePasswordByUsername(username, req))
                .build());
    }
    
//    @PreAuthorize("hasAuthority('Admin')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Roles', 'ADD')")
    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<Role>> createRole(@RequestBody Role req) {

        if (roleRepository.findByNameIgnoreCase(req.getName()).isPresent()) {
            throw new RuntimeException("Role already exists");
        }

        Role role = new Role();
        role.setName(req.getName());

        return ResponseEntity.ok(
            ApiResponse.<Role>builder()
                .success(true)
                .message("Role created successfully")
                .data(roleRepository.save(role))
                .build()
        );
    }
    
//    @PreAuthorize("hasAuthority('Admin')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Roles', 'EDIT')")
    @PutMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<Role>> updateRole(
            @PathVariable Long id,
            @RequestBody Role req
    ) {

        Role existing = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        existing.setName(req.getName());

        return ResponseEntity.ok(
            ApiResponse.<Role>builder()
                .success(true)
                .message("Role updated successfully")
                .data(roleRepository.save(existing))
                .build()
        );
    }
}

//@RestController
//@RequestMapping("/crm/users")
//@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:3000") // React
//public class UserController {
//
//    private final UserService userService;
//    private final UserRepository userRepository;
//    private final RoleRepository roleRepository;
//    @PreAuthorize("hasAuthority('Admin')")
//    @PostMapping
//    public ResponseEntity<?> createUser(@RequestBody UserRequest req) {
//        return ResponseEntity.ok(userService.createUser(req));
//    }
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @GetMapping("/all")
//    public ResponseEntity<?> getAllUsers() {
//        return ResponseEntity.ok(userService.getAllUsers());
//    }
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @PutMapping("/{id}")
//    public ResponseEntity<?> updateUser(
//            @PathVariable Long id,
//            @RequestBody UserRequest req,
//            Authentication auth
//    ) {
//
//        String username = auth.getName();
//        User loggedInUser = userRepository.findByUsername(username)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // if not admin AND trying to update others
//        if (!loggedInUser.getRoles().stream().anyMatch(r -> r.getName().equalsIgnoreCase("Admin"))
//            && !loggedInUser.getId().equals(id)) {
//
//            throw new RuntimeException("You can only update your own profile");
//        }
//
//        return ResponseEntity.ok(userService.updateUser(id, req));
//    }
//    
//    @PreAuthorize("hasAuthority('Admin')")
//    @PutMapping("/{id}/change-password")
//    public ResponseEntity<?> changePassword(
//            @PathVariable Long id,
//            @RequestBody ChangePasswordRequest req
//    ) {
//        return ResponseEntity.ok(userService.changePassword(id, req));
//    }
//    
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @PutMapping("/{id}/status")
//    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
//        return ResponseEntity.ok(userService.toggleStatus(id));
//    }
//    
//    
//    @PreAuthorize("hasAuthority('Admin')")
//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
//        userService.deleteUser(id);
//        return ResponseEntity.ok("Deleted successfully");
//    }
//    
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @GetMapping
//    public ResponseEntity<?> getUsers(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String search
//    ) {
//        return ResponseEntity.ok(userService.getUsers(page, size, search));
//    }
//    
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @GetMapping("/roles")
//    public List<Role> getRoles() {
//        return roleRepository.findAll();
//    }
//    
//    
//    @GetMapping("/me")
//    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
//
//        String username = authentication.getName();
//
//        return ResponseEntity.ok(userService.getByUsername(username));
//    }
//    
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @PutMapping("/me")
//    public ResponseEntity<?> updateMyProfile(
//            Authentication authentication,
//            @RequestBody UserRequest req
//    ) {
//        String username = authentication.getName();
//        return ResponseEntity.ok(userService.updateByUsername(username, req));
//    }
//    
//    
//    @PreAuthorize("hasAnyAuthority('Admin','User')")
//    @PutMapping("/me/change-password")
//    public ResponseEntity<?> changeMyPassword(
//            Authentication authentication,
//            @RequestBody ChangePasswordRequest req
//    ) {
//        String username = authentication.getName();
//        return ResponseEntity.ok(userService.changePasswordByUsername(username, req));
//    }
//}
