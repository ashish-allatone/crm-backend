package com.crm.dpdp.service;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.crm.dto.DpdpLoginRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DpdpTokenServiceImpl implements DpdpTokenService {

    private final RestTemplate restTemplate;

    @Value("${dpdp.base-url}")
    private String baseUrl;

    @Value("${dpdp.login-url}")
    private String loginUrl;

    @Value("${dpdp.username}")
    private String username;

    @Value("${dpdp.password}")
    private String password;

    private String jwtToken;

    private LocalDateTime expiryTime;

    @Override
    public synchronized String getToken() {

        if (jwtToken == null || expiryTime == null
                || LocalDateTime.now().isAfter(expiryTime)) {

            refreshToken();
        }

        return jwtToken;
    }

    @Override
    public synchronized void refreshToken() {

        DpdpLoginRequest request = new DpdpLoginRequest();

        request.setEmail(username);
        request.setPassword(password);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<DpdpLoginRequest> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        baseUrl + loginUrl,
                        HttpMethod.POST,
                        entity,
                        Map.class);

        Map body = response.getBody();

        Map data = (Map) body.get("data");

        jwtToken = (String) data.get("token");

        // Assume JWT validity = 30 minutes
        expiryTime = LocalDateTime.now().plusMinutes(25);

    }

}
