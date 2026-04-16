package com.crm.dto;
import lombok.*;
@Getter @Setter
public class ChangePasswordRequest {
    private String password;
    private String confirmPassword;
}
