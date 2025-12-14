package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveEmployeeRequest {
    @NotNull(message = "ID do usuário é obrigatório")
    private Long userId;
    
    @NotNull(message = "Status de aprovação é obrigatório")
    private Boolean approved;
    
    private String notes;
}
