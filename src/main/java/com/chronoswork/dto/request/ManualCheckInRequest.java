package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ManualCheckInRequest {
    @NotNull(message = "Data/hora do check-in é obrigatória")
    private LocalDateTime checkIn;
    
    private String reason;
    
    private String checkInLocation;
    
    private Double latitude;
    
    private Double longitude;
}
