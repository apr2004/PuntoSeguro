package com.puntoseguro.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

@Data
public class StudentSummaryResponse {
    @NotBlank
    private String resumenContextual;
    @NotNull
    private List<@NotNull @Valid Signal> senalesDetectadas;
    @NotNull @Size(max = 2)
    private List<@NotBlank String> pautasOrientativas;
    @NotNull
    private String limitacionDatos;

    @Data
    public static class Signal {
        @NotBlank
        private String descripcion;
        @NotNull @Size(min = 1)
        private List<@NotBlank String> referencias;
    }
}