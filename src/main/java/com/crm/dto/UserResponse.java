package com.crm.dto;
import lombok.*;
@Getter @Setter
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String role;
    private Boolean status;
    
    private Long organizationId;

    private String organizationName;
    private Boolean allOrganizations;
}
