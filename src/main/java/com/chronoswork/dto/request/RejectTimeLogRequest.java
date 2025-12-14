package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RejectTimeLogRequest {
    @NotNull(message = "ID do registro de ponto é obrigatório")
    private Long timeLogId;
    
    @NotBlank(message = "Motivo da rejeição é obrigatório")
    private String rejectionReason;
}
