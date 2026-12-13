package com.puntoseguro.service;

import com.puntoseguro.dto.StudentSummaryResponse;
import com.puntoseguro.exception.StudentSummaryUnavailableException;
import com.puntoseguro.llm.LlmClient;
import com.puntoseguro.llm.LlmProperties;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class StudentSummaryService {
    private static final String SYSTEM_PROMPT = ReportCategorizationService.prompt("sintesis-alumno");
    private static final ObjectReader RESPONSE_READER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .withCoercionConfig(LogicalType.Textual, config -> config
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build().readerFor(StudentSummaryResponse.class);
    private static final Map<String, Object> TEXT = Map.of("type", "string");


    private final StudentAccessService access;
    private final StudentSummaryContext context;
    private final LlmClient llm;
    private final LlmProperties properties;
    private final JsonMapper json;
    private final Validator validator;

    public StudentSummaryResponse generate(Integer sid, PuntoSeguroPrincipal principal, String focus) {
        access.write(principal, sid);
        if (!properties.isStudentSummaryDemoEnabled()) {
            throw new StudentSummaryUnavailableException();
        }

        var facts = context.load(sid, LocalDate.now(ZoneId.of("Europe/Madrid")));
        String message = json.writeValueAsString(Map.of("datos", facts, "focoConsulta", focus == null ? "" : focus.strip()));
        var schema = responseSchema(List.copyOf(facts.keySet()));
        for (int attempt = 0; attempt < 2; attempt++) {
            var result = requestSummary(message, schema);
            if (result != null && validator.validate(result).isEmpty()
                    && result.getSenalesDetectadas().stream().flatMap(signal -> signal.getReferencias().stream())
                            .allMatch(facts::containsKey)) {
                if (facts.isEmpty()) {
                    result.setLimitacionDatos("No hay registros recientes de asistencia, calificaciones ni observaciones para elaborar una síntesis.");
                }
                return result;
            }
        }
        throw new StudentSummaryUnavailableException();
    }

    private StudentSummaryResponse requestSummary(String message, Map<String, Object> schema) {
        String output;
        try {
            output = llm.generate(SYSTEM_PROMPT, message, schema);
        } catch (RuntimeException exception) {
            // El proveedor puede incluir datos de la petición en el error.
            throw new StudentSummaryUnavailableException();
        }

        if (output == null || output.isBlank()) {
            return null;
        }
        try {
            return RESPONSE_READER.readValue(output);
        } catch (JacksonException exception) {
            return null;
        }
    }

    private static Map<String, Object> responseSchema(List<String> knownReferences) {
        var reference = knownReferences.isEmpty() ? TEXT : Map.<String, Object>of("type", "string", "enum", knownReferences);
        var signal = objectSchema(Map.of("descripcion", TEXT, "referencias", arraySchema(reference)));
        return objectSchema(Map.of(
                "resumenContextual", TEXT,
                "senalesDetectadas", arraySchema(signal),
                "pautasOrientativas", arraySchema(TEXT),
                "limitacionDatos", TEXT));
    }

    private static Map<String, Object> objectSchema(Map<String, Object> properties) {
        return Map.of("type", "object", "properties", properties,
                "required", List.copyOf(properties.keySet()), "additionalProperties", false);
    }

    private static Map<String, Object> arraySchema(Map<String, Object> items) {
        return Map.of("type", "array", "items", items);
    }
}