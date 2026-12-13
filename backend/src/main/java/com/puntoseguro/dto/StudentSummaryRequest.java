package com.puntoseguro.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StudentSummaryRequest {
    @Size(max = 500)
    private String focoConsulta;
}