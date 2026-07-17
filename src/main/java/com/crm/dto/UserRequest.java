package com.crm.dto;

import lombok.*;

@Getter @Setter
public class UserRequest {

	private String firstName;  
    private String lastName;   
    private String username;
    private String email;
    private String employeeNo;
    private String mobile;
    private String gender;
    private String dob;
    private String address;

    private String roleName; // 🔥 SINGLE ROLE (abhi ke liye)
    private String password;
    
    private Long organizationId;
    
    private Boolean allOrganizations;
}
