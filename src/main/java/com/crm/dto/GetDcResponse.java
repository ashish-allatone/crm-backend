package com.crm.dto;

import java.util.List;

import lombok.Data;

@Data
public class GetDcResponse {
    private Integer TPAId;
    private List<DC> DCList;

    @Data
    public static class DC {
        private Long Id;
        private String Name;
        private String PinCode;
        private Boolean IsHomeVisitAvailable;
    }
}