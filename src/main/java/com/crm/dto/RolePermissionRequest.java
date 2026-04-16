package com.crm.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RolePermissionRequest {
    private Long roleId;
    private List<PermissionRequest> permissions;
}
