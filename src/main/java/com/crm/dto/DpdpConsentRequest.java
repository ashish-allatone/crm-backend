package com.crm.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DpdpConsentRequest {

    private String sourceApplication;

    private String entityType;

    private Long entityId;

    private String entityName;

    private String email;

    private String mobile;
    
    private String purposeCode;

    

    private String privacyNoticeVersion;

    private Boolean consentGiven;

    private String remarks;
    
    private Long privacyNoticeId;

    private String privacyNoticeTitle;

    private LocalDateTime privacyNoticePublishedAt;

    private String consentMethod;

    private String consentSource;

    private String acceptedBy;

    private String ipAddress;

    private String userAgent;

}
