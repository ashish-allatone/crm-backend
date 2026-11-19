package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import com.crm.dto.AppointmentListResponse;
import com.crm.dto.AppointmentRequest;
import com.crm.dto.AppointmentResponse;

public interface AppointmentService {

    List<AppointmentListResponse> getTodayAppointments();

    List<AppointmentListResponse> getUpcomingAppointments();
    
    AppointmentResponse create(AppointmentRequest request);
    
    AppointmentResponse update(Long id, AppointmentRequest request);
    
//    Page<AppointmentListResponse> getAppointments(int page, int size, String search, String type , Long organizationId);
    Page<AppointmentListResponse> getAppointments(
            int page,
            int size,
            String search,
            String type,
            Long organizationId,
            Authentication authentication
    );
    
    AppointmentResponse getById(Long id);
    
    Page<AppointmentListResponse> getTestModuleAppointments(

            int page,

            int size,

            String search,

            String type,

            Long organizationId,

            Authentication authentication);
    
    void delete(Long id, Authentication authentication);
    
    void markAppointmentDone(
            Long id,
            Authentication authentication
    );

    void markAppointmentNotDone(
            Long id,
            Authentication authentication
    );
    
    AppointmentResponse reschedule(
            Long id,
            String visitDate,
            String visitTime,
            Authentication authentication
    );
    
    Page<AppointmentListResponse> getInvoiceEligibleAppointments(
            int page,
            int size,
            String search,
            Long organizationId,
            Authentication authentication
    );
    
}