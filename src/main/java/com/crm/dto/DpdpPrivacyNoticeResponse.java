package com.crm.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DpdpPrivacyNoticeResponse {

    private Long id;

    private String version;

    private String title;
    
    private String content;

    private LocalDate effectiveDate;

    private Boolean published;

    private String status;

    private LocalDateTime publishedAt;

}
