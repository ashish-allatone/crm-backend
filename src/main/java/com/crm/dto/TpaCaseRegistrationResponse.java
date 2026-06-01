package com.crm.dto;



import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TpaCaseRegistrationResponse {

    private String ResponseStatus;

    private String ResponseMessage;

    private String ProposalNo;

    private String TPA_Code;
}
