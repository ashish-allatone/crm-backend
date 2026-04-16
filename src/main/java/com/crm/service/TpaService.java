package com.crm.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.crm.dto.GetDcRequest;
import com.crm.dto.GetDcResponse;
import com.crm.dto.TpaScheduleRequest;
import com.crm.dto.TpaScheduleResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TpaService {

    private final RestTemplate restTemplate = new RestTemplate();

    public GetDcResponse getDc(String url, GetDcRequest req) {
        return restTemplate.postForObject(url, req, GetDcResponse.class);
    }

    public TpaScheduleResponse schedule(String url, TpaScheduleRequest req) {
        return restTemplate.postForObject(url, req, TpaScheduleResponse.class);
    }

    public void updateStatus(String url, Object body) {
        restTemplate.postForObject(url, body, String.class);
    }
}
