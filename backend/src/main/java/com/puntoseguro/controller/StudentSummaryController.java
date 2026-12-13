package com.puntoseguro.controller;

import com.puntoseguro.dto.StudentSummaryRequest;
import com.puntoseguro.dto.StudentSummaryResponse;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import com.puntoseguro.service.StudentSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class StudentSummaryController {
    private final StudentSummaryService summaries;

    @Operation(summary = "Generar una síntesis orientativa del alumno",
            description = "Demo con datos ficticios. El centro o el docente asignado puede indicar un foco de hasta 500 caracteres.")
    @ApiResponse(responseCode = "200", description = "Síntesis y referencias a los datos aportados")
    @ApiResponse(responseCode = "400", description = "Petición no válida (VALIDATION_ERROR, campo focoConsulta)")
    @ApiResponse(responseCode = "401", description = "Autenticación necesaria (UNAUTHENTICATED)")
    @ApiResponse(responseCode = "403", description = "Rol o asignación no permitidos (ACCESS_DENIED)")
    @ApiResponse(responseCode = "404", description = "Estudiante no encontrado")
    @ApiResponse(responseCode = "503", description = "Síntesis no disponible (AI_SUMMARY_UNAVAILABLE o DATABASE_UNAVAILABLE)")
    @PostMapping("/students/{sid}/ai-summary")
    public StudentSummaryResponse generate(@PathVariable Integer sid,
            @AuthenticationPrincipal PuntoSeguroPrincipal principal,
            @Valid @RequestBody(required = false) StudentSummaryRequest request) {
        return summaries.generate(sid, principal, request == null ? null : request.getFocoConsulta());
    }
}