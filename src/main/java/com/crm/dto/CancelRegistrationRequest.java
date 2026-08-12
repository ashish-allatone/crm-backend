package com.crm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelRegistrationRequest {

    @NotBlank(message = "Cancellation reason is required")
    private String reason;

}
