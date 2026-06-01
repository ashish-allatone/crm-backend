package com.crm.controller.tpa;

import com.crm.dto.GetDcRequest;
import com.crm.service.TpaDcService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tpa")
@RequiredArgsConstructor
public class TpaController {

    private final TpaDcService service;

    @PostMapping("/get-dc")
    public ResponseEntity<?> getDc(
            @RequestBody GetDcRequest request
    ) {

        return ResponseEntity.ok(
                service.getDc(request)
        );
    }
}
