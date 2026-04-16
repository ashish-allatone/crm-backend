package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.crm.dto.AppointmentListResponse;
import com.crm.dto.AppointmentRequest;
import com.crm.dto.AppointmentResponse;

public interface AppointmentService {

    List<AppointmentListResponse> getTodayAppointments();

    List<AppointmentListResponse> getUpcomingAppointments();
    
    AppointmentResponse create(AppointmentRequest request);
    
    AppointmentResponse update(Long id, AppointmentRequest request);
    
    Page<AppointmentListResponse> getAppointments(int page, int size, String search, String type , Long organizationId);
    
    AppointmentResponse getById(Long id);
    
}