package com.puntoseguro.service;

import com.puntoseguro.dto.CaseFollowUp.Advice;
import com.puntoseguro.dto.CaseFollowUp.AdviceItem;
import com.puntoseguro.dto.CaseFollowUp.Precedent;
import com.puntoseguro.dto.CaseFollowUp.Recommendations;
import com.puntoseguro.entity.CaseMeasure.Kind;
import com.puntoseguro.entity.ConfirmedCase;
import com.puntoseguro.entity.enums.HarassmentType;
import com.puntoseguro.entity.enums.Recurrence;
import com.puntoseguro.llm.LlmClient;
import com.puntoseguro.repository.ConfirmedCaseRepository;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import jakarta.validation.Validator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Recomendaciones de actuación (HU12). El LLM redacta la recomendación a partir de los Precedentes agregados,
 * del Caso confirmado actual y del contexto reciente del alumno. Nunca recibe texto libre, fechas ni
 * identificadores de casos anteriores (ADR-0002). Si el LLM falla, se devuelven los Precedentes sin redactar.
 */
@Service
@RequiredArgsConstructor
public class RecommendationAdviceService {
    private static final int ATTEMPTS = 2;
    private static final String SYSTEM_PROMPT = ReportCategorizationService.prompt("recomendacion");

    private final CaseFollowUpService followUp;
    private final ConfirmedCaseRepository cases;
    private final StudentSummaryContext context;
    private final LlmClient llm;
    private final JsonMapper json;
    private final Validator validator;

    public Advice advise(Integer studentId, Integer caseId, PuntoSeguroPrincipal principal) {
        // Comprueba el acceso y obtiene los Precedentes agregados (mínimo de tres alumnos por grupo).
        Recommendations base = followUp.recommendations(studentId, caseId, principal);
        ConfirmedCase current = cases.findByIdAndStudentId(caseId, studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caso confirmado no encontrado."));

        return compose(current.getType(), current.getRecurrence(), base, studentContext(studentId));
    }

    /** Pide al LLM la redacción y la valida. Sin redacción válida, devuelve los Precedentes sin redactar. */
    public Advice compose(HarassmentType type, Recurrence recurrence, Recommendations base, Map<String, Object> studentContext) {
        String message = json.writeValueAsString(llmInput(type, recurrence, base, studentContext));
        Set<Kind> recommendable = EnumSet.noneOf(Kind.class);
        base.getPrecedentes().forEach(precedent -> recommendable.add(precedent.getMedidaAplicada()));
        var schema = schema(recommendable);

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            LlmAdvice result;
            try {
                result = json.readValue(llm.generate(SYSTEM_PROMPT, message, schema), LlmAdvice.class);
            } catch (RuntimeException exception) {
                continue; // sin respuesta, JSON inválido o error del proveedor: se reintenta y, si no, se degrada
            }
            if (isValid(result, recommendable)) {
                return new Advice(true, result.getResumen().strip(), result.getRecomendaciones(),
                        base.getPrecedentes(), base.getPautasGenerales());
            }
        }
        return new Advice(false, null, List.of(), base.getPrecedentes(), base.getPautasGenerales());
    }

    /** Lo único que sale hacia el LLM. Se construye a mano para que no se cuele ningún campo del caso. */
    private static Map<String, Object> llmInput(HarassmentType type, Recurrence recurrence, Recommendations base,
                                                Map<String, Object> studentContext) {
        var precedents = base.getPrecedentes().stream().map(RecommendationAdviceService::precedentFacts).toList();
        var input = new LinkedHashMap<String, Object>();
        input.put("casoActual", Map.of("tipoAcoso", type.name(), "reiteracion", recurrence.name()));
        input.put("precedentes", precedents);
        input.put("pautasGenerales", base.getPautasGenerales());
        input.put("contextoAlumno", studentContext);
        return input;
    }

    private static Map<String, Object> precedentFacts(Precedent precedent) {
        return Map.of("medida", precedent.getMedidaAplicada().name(),
                "coincidencias", precedent.getCoincidencias(),
                "resultadosObservados", precedent.getResultadosObservados().stream().map(Enum::name).toList());
    }

    /**
     * Contexto reciente del alumno actual (asistencia y calificaciones). Las observaciones del profesorado
     * se cuentan pero no se envían: su texto libre puede nombrar a otras personas.
     */
    private Map<String, Object> studentContext(Integer studentId) {
        var facts = context.load(studentId, LocalDate.now(ZoneId.of("Europe/Madrid")));
        var result = new LinkedHashMap<String, Object>();
        int observations = 0;
        for (var entry : facts.entrySet()) {
            if (entry.getValue() instanceof Map<?, ?> value && value.containsKey("observacion")) observations++;
            else result.put(entry.getKey(), entry.getValue());
        }
        result.put("observacionesRecientes", observations);
        return result;
    }

    private boolean isValid(LlmAdvice result, Set<Kind> recommendable) {
        if (result == null || result.getResumen() == null || result.getResumen().isBlank()
                || result.getRecomendaciones() == null) return false;
        var items = result.getRecomendaciones();
        if (recommendable.isEmpty()) return items.isEmpty(); // sin Precedentes solo caben pautas generales
        var seen = EnumSet.noneOf(Kind.class);
        return !items.isEmpty() && items.stream().allMatch(item -> item != null && validator.validate(item).isEmpty()
                && recommendable.contains(item.getMedida()) && seen.add(item.getMedida()));
    }

    private static Map<String, Object> schema(Set<Kind> recommendable) {
        var kinds = (recommendable.isEmpty() ? EnumSet.allOf(Kind.class) : recommendable).stream().map(Enum::name).toList();
        var item = object(Map.of("medida", Map.of("type", "string", "enum", kinds), "motivo", Map.of("type", "string")));
        return object(Map.of("resumen", Map.of("type", "string"), "recomendaciones", Map.of("type", "array", "items", item)));
    }

    private static Map<String, Object> object(Map<String, Object> properties) {
        return Map.of("type", "object", "properties", properties,
                "required", List.copyOf(new TreeSet<>(properties.keySet())), "additionalProperties", false);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class LlmAdvice {
        private String resumen;
        private List<AdviceItem> recomendaciones;
    }
}
