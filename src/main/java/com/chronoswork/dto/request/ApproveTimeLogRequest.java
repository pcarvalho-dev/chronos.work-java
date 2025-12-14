package com.chronoswork.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveTimeLogRequest {
    @NotNull(message = "ID do registro de ponto é obrigatório")
    private Long timeLogId;
}
