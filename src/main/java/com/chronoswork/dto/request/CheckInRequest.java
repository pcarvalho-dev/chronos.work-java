package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInRequest {
    @NotNull(message = "Latitude é obrigatória")
    private Double latitude;
    
    @NotNull(message = "Longitude é obrigatória")
    private Double longitude;
}
