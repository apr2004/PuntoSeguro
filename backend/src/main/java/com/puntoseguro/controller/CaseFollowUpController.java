package com.puntoseguro.controller;

import com.puntoseguro.dto.CaseFollowUp.*;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import com.puntoseguro.service.CaseFollowUpService;
import com.puntoseguro.service.RecommendationAdviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students/{sid}/confirmed-cases")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "400", description = "Datos no válidos")
@ApiResponse(responseCode = "401", description = "Autenticación necesaria")
@ApiResponse(responseCode = "403", description = "Sin permiso sobre el seguimiento")
@ApiResponse(responseCode = "404", description = "Recurso no encontrado en ese seguimiento")
public class CaseFollowUpController {
    private final CaseFollowUpService followUp;
    private final RecommendationAdviceService advice;

    @GetMapping
    @Operation(summary = "Listar casos confirmados del estudiante")
    public List<CaseResponse> cases(@PathVariable Integer sid, @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.listCases(sid, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", description = "Caso registrado")
    @Operation(summary = "Registrar un caso confirmado por el centro")
    public CaseResponse confirm(@PathVariable Integer sid, @Valid @RequestBody CaseRequest request,
                                @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.confirm(sid, request, principal);
    }

    @GetMapping("/{cid}/measures")
    @Operation(summary = "Listar las medidas de un caso confirmado")
    public List<MeasureResponse> measures(@PathVariable Integer sid, @PathVariable Integer cid,
                                          @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.listMeasures(sid, cid, principal);
    }

    @PostMapping("/{cid}/measures")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", description = "Medida registrada con su primera versión")
    @Operation(summary = "Registrar una medida de seguimiento")
    public MeasureResponse createMeasure(@PathVariable Integer sid, @PathVariable Integer cid,
                                         @Valid @RequestBody MeasureRequest request,
                                         @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.createMeasure(sid, cid, request, principal);
    }

    @PutMapping("/{cid}/measures/{mid}")
    @ApiResponse(responseCode = "409", description = "La medida se editó desde otra sesión")
    @Operation(summary = "Actualizar una medida y conservar la versión anterior")
    public MeasureResponse updateMeasure(@PathVariable Integer sid, @PathVariable Integer cid, @PathVariable Integer mid,
                                         @Valid @RequestBody MeasureUpdate request,
                                         @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.updateMeasure(sid, cid, mid, request, principal);
    }

    @GetMapping("/{cid}/measures/{mid}/history")
    @Operation(summary = "Consultar el historial de una medida del caso")
    public List<HistoryResponse> history(@PathVariable Integer sid, @PathVariable Integer cid, @PathVariable Integer mid,
                                          @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.history(sid, cid, mid, principal);
    }

    @GetMapping("/{cid}/recommendations")
    @Operation(summary = "Consultar medidas de casos anteriores agrupadas por coincidencias")
    public Recommendations recommendations(@PathVariable Integer sid, @PathVariable Integer cid,
                                            @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.recommendations(sid, cid, principal);
    }

    @PostMapping("/{cid}/recommendations/advice")
    @Operation(summary = "Redactar con IA una recomendación de actuación a partir de Precedentes agregados",
            description = "Si el LLM no está disponible, devuelve generadaPorIa=false con los Precedentes agregados.")
    public Advice advice(@PathVariable Integer sid, @PathVariable Integer cid,
                         @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return advice.advise(sid, cid, principal);
    }

    @GetMapping("/{cid}/recommendations/decisions")
    @Operation(summary = "Listar las decisiones sobre las medidas recomendadas")
    public List<DecisionResponse> decisions(@PathVariable Integer sid, @PathVariable Integer cid,
                                            @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.listDecisions(sid, cid, principal);
    }

    @PostMapping("/{cid}/recommendations/decisions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Marcar una medida recomendada como aplicada o descartada",
            description = "Una medida aplicada se registra como Medida del caso en seguimiento.")
    @ApiResponse(responseCode = "409", description = "Ya existe una decisión sobre esa medida")
    public DecisionResponse decide(@PathVariable Integer sid, @PathVariable Integer cid,
                                   @Valid @RequestBody DecisionRequest request,
                                   @AuthenticationPrincipal PuntoSeguroPrincipal principal) {
        return followUp.decide(sid, cid, request, principal);
    }
}
