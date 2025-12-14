package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ManualCheckOutRequest {
    @NotNull(message = "ID do registro de ponto é obrigatório")
    private Long timeLogId;
    
    @NotNull(message = "Data/hora do check-out é obrigatória")
    private LocalDateTime checkOut;
    
    private String reason;
    
    private String checkOutLocation;
    
    private Double outLatitude;
    
    private Double outLongitude;
}
