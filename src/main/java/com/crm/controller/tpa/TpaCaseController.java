package com.crm.controller.tpa;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.RescheduleRequest;
import com.crm.dto.StatusRequest;
import com.crm.dto.TpaCaseRegistrationRequest;
import com.crm.service.TpaCaseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tpa")
@RequiredArgsConstructor
public class TpaCaseController {

    private final TpaCaseService service;

    @PostMapping("/case-registration")
    public ResponseEntity<?> register(
            @RequestBody List<TpaCaseRegistrationRequest> req
    ) {

        return ResponseEntity.ok(
                service.register(req)
        );
    }
    
    // ✅ STATUS API
    @PostMapping("/status")
    public ResponseEntity<?> status(
            @RequestBody StatusRequest req
    ) {
        return ResponseEntity.ok(
                service.getStatus(req)
        );
    }
    
 // ✅ RESCHEDULE API
//    @PutMapping("/reschedule/{applicationNumber}")
//    public ResponseEntity<?> reschedule(
//            @PathVariable String applicationNumber,
//            @RequestBody RescheduleRequest req
//    ) {
//        return ResponseEntity.ok(
//                service.reschedule(applicationNumber, req)
//        );
//    }
    @PostMapping("/reschedule")
    public ResponseEntity<?> reschedule(
            @RequestBody RescheduleRequest req
    ) {
        return ResponseEntity.ok(
                service.reschedule(req)
        );
    }
}
