package com.crm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(unique = true)
    private String username;

    private String email;

    @Column(name = "employee_no")
    private String employeeNo;

    private String mobile;

    private String gender;

    private LocalDate dob;

    @Column(length = 1000)
    private String address;

    private Boolean status = true;

    private String password;

    // 🔥 CHANGE: LAZY instead of EAGER (performance)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    @Column(name = "all_organizations")
    private Boolean allOrganizations = false;
    
    @ManyToOne
    @JoinColumn(name = "organization_id")
    @JsonIgnoreProperties({"users"})
    private Organization organization;
}
