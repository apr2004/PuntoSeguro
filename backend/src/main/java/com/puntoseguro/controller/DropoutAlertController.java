package com.puntoseguro.controller;

import com.puntoseguro.dto.DropoutAlertResponse;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import com.puntoseguro.service.DropoutRiskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dropout-alerts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Autenticación necesaria")
@ApiResponse(responseCode = "403", description = "Solo centro y docentes")
public class DropoutAlertController {
    private final DropoutRiskService risk;

    @GetMapping
    @Operation(summary = "Listar indicios de abandono escolar y sus factores",
            description = "El centro consulta todo el alumnado y el docente solo sus alumnos asignados.")
    public List<DropoutAlertResponse> list(@AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return risk.alerts(principal);
    }
}
