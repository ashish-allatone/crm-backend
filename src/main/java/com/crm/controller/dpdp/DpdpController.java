package com.crm.controller.dpdp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dpdp.service.DpdpIntegrationService;
import com.crm.dto.ApiResponse;
import com.crm.dto.DpdpPrivacyNoticeResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dpdp")
@RequiredArgsConstructor
public class DpdpController {

    private final DpdpIntegrationService dpdpIntegrationService;

    @GetMapping("/privacy-notice")
    public ApiResponse<DpdpPrivacyNoticeResponse> latestNotice() {

        return ApiResponse.<DpdpPrivacyNoticeResponse>builder()
                .success(true)
                .message("Privacy Notice fetched successfully")
                .data(dpdpIntegrationService.getLatestPrivacyNotice())
                .build();
    }

}
