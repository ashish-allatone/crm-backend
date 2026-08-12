package com.crm.dpdp.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.crm.dto.DpdpConsentRequest;
import com.crm.dto.DpdpPrivacyNoticeResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DpdpIntegrationServiceImpl
        implements DpdpIntegrationService {

    private final RestTemplate restTemplate;

    private final DpdpTokenService tokenService;

    @Value("${dpdp.base-url}")
    private String baseUrl;

    @Value("${dpdp.privacy-url}")
    private String privacyUrl;

    @Value("${dpdp.consent-url}")
    private String consentUrl;

    @Override
    public DpdpPrivacyNoticeResponse getLatestPrivacyNotice() {

        return executePrivacyNoticeRequest();

    }

    @Override
    public void saveConsent(DpdpConsentRequest request) {

        executeConsentRequest(request);

    }

    private DpdpPrivacyNoticeResponse executePrivacyNoticeRequest() {

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(tokenService.getToken());

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        try {

            ResponseEntity<Map> response =
                    restTemplate.exchange(
                            baseUrl + privacyUrl,
                            HttpMethod.GET,
                            entity,
                            Map.class);

            Map body = response.getBody();

            Map data = (Map) body.get("data");

            DpdpPrivacyNoticeResponse dto =
                    new DpdpPrivacyNoticeResponse();

            dto.setId(
                    Long.valueOf(data.get("id").toString()));

            dto.setTitle(
                    (String) data.get("title"));

            dto.setVersion(
                    (String) data.get("version"));
            
            dto.setContent(
                    (String) data.get("content"));

            dto.setEffectiveDate(
                    LocalDate.parse(
                            data.get("effectiveDate").toString()
                    )
            );

            dto.setPublished(
                    Boolean.valueOf(
                            data.get("published").toString()
                    )
            );

            dto.setStatus(
                    (String) data.get("status")
            );

            if (data.get("publishedAt") != null) {
                dto.setPublishedAt(
                        LocalDateTime.parse(
                                data.get("publishedAt").toString()
                        )
                );
            }

            return dto;

        } catch (HttpClientErrorException.Unauthorized ex) {

            tokenService.refreshToken();

            return executePrivacyNoticeRequest();

        }

    }

    private void executeConsentRequest(
            DpdpConsentRequest request) {

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(tokenService.getToken());

        headers.setContentType(
                MediaType.APPLICATION_JSON);

        HttpEntity<DpdpConsentRequest> entity =
                new HttpEntity<>(request, headers);

        try {

            restTemplate.exchange(
                    baseUrl + consentUrl,
                    HttpMethod.POST,
                    entity,
                    String.class);

        } catch (HttpClientErrorException.Unauthorized ex) {

            tokenService.refreshToken();

            executeConsentRequest(request);

        }

    }

}
