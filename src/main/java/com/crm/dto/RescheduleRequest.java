package com.crm.dto;

import lombok.Data;

@Data
public class RescheduleRequest {

    private String visitDate;

    private String visitSlot;
}