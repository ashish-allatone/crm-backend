package com.crm.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.crm.dto.GetDcRequest;
import com.crm.dto.GetDcResponse;
import com.crm.dto.TpaScheduleRequest;
import com.crm.dto.TpaScheduleResponse;
import com.crm.entity.Tpa;
import com.crm.repository.TpaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TpaOrchestratorService {

    private final TpaRepository tpaRepo;
    private final TpaService tpaService;

    public TpaScheduleResponse process(
            GetDcRequest dcReq,
            TpaScheduleRequest scheduleReq) {

        List<Tpa> tpas = tpaRepo.findByActiveTrueOrderByPriorityAsc();

        for (Tpa tpa : tpas) {

            try {
                // STEP 1 → GETDC
                GetDcResponse dcRes = tpaService.getDc(
                        tpa.getGetDcUrl(),
                        dcReq
                );

                if (dcRes == null || dcRes.getDCList().isEmpty()) {
                    continue;
                }

                // STEP 2 → select DC
                GetDcResponse.DC dc = dcRes.getDCList().get(0);

                // STEP 3 → set DC
                scheduleReq.getPackageSchedule().get(0)
                        .setLabId(String.valueOf(dc.getId()));
                scheduleReq.getPackageSchedule().get(0)
                        .setLabName(dc.getName());

                // STEP 4 → schedule
                TpaScheduleResponse res = tpaService.schedule(
                        tpa.getScheduleUrl(),
                        scheduleReq
                );

                if ("Success".equalsIgnoreCase(res.getResponseStatus())) {
                    return res;
                }

            } catch (Exception e) {
                // try next TPA
            }
        }

        throw new RuntimeException("All TPA failed");
    }
}