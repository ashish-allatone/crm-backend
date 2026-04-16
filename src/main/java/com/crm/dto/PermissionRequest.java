package com.crm.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PermissionRequest {
    private String module;
    private Boolean canView;
    private Boolean canAdd;
    private Boolean canEdit;
}
