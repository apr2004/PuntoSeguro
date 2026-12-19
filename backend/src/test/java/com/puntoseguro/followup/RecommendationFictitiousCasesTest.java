package com.puntoseguro.followup;

import com.puntoseguro.dto.CaseFollowUp.Advice;
import com.puntoseguro.dto.CaseFollowUp.Precedent;
import com.puntoseguro.dto.CaseFollowUp.Recommendations;
import com.puntoseguro.entity.CaseMeasure.Kind;
import com.puntoseguro.entity.CaseMeasure.Outcome;
import com.puntoseguro.entity.enums.HarassmentType;
import com.puntoseguro.entity.enums.Recurrence;
import com.puntoseguro.llm.LlmProperties;
import com.puntoseguro.llm.OpenAiCompatibleLlmClient;
import com.puntoseguro.service.RecommendationAdviceService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HU12 (#65): Recomendación de actuación con el LLM real y Precedentes ficticios (ver docs/adr/0001 y 0002).
 * Se ejecuta a mano, con la clave en el entorno:
 *   PUNTOSEGURO_LLM_API_KEY=... bash ./mvnw test -Dtest=RecommendationFictitiousCasesTest
 * Se salta si no hay clave. Comprueba la estructura y las Medidas, no el texto, porque el modelo no es determinista.
 * Resultados registrados en docs/pruebas/HU12-recomendaciones-casos-ficticios.md.
 */
@EnabledIf("llmConfigured")
class RecommendationFictitiousCasesTest {
    private static final List<String> GENERAL = List.of(
            "Revisar el contexto con orientación y aplicar el protocolo del centro.",
            "Acordar con el equipo responsable una medida de apoyo y una fecha de seguimiento.");
    static RecommendationAdviceService service;

    static boolean llmConfigured() { return !env("PUNTOSEGURO_LLM_API_KEY", "").isBlank(); }
    static String env(String name, String fallback) { return Optional.ofNullable(System.getenv(name)).orElse(fallback); }

    @BeforeAll static void realLlm() {
        var p = new LlmProperties();
        p.setUrl(env("PUNTOSEGURO_LLM_URL", "https://api.groq.com/openai/v1"));
        p.setModel(env("PUNTOSEGURO_LLM_MODELO", "openai/gpt-oss-20b"));
        p.setApiKey(env("PUNTOSEGURO_LLM_API_KEY", ""));
        p.setTimeoutSeconds(Integer.parseInt(env("PUNTOSEGURO_LLM_TIMEOUT", "60")));
        var validator = Validation.buildDefaultValidatorFactory().getValidator();
        service = new RecommendationAdviceService(null, null, null, new OpenAiCompatibleLlmClient(p), new JsonMapper(), validator);
    }

    @Test void prioritisesTheMeasureWithMoreMatchesAndFavourableResults() {
        var base = new Recommendations(List.of(
                new Precedent(Kind.ENTREVISTA, List.of("TIPO_ACOSO", "REITERACION"), List.of(Outcome.FAVORABLE)),
                new Precedent(Kind.SUPERVISION, List.of("TIPO_ACOSO"), List.of(Outcome.SIN_MEJORA))), List.of());
        var advice = record("Ciberacoso reiterado con precedentes favorables y sin mejora", service.compose(HarassmentType.CIBERACOSO, Recurrence.SI, base,
                Map.of("D1", Map.of("tipoAsistencia", "Falta", "registros", 3), "observacionesRecientes", 1)));
        assertTrue(advice.isGeneradaPorIa());
        assertEquals(Kind.ENTREVISTA, advice.getRecomendaciones().get(0).getMedida());
    }

    @Test void explainsUnknownResultsWithoutInventingThem() {
        var base = new Recommendations(List.of(
                new Precedent(Kind.APOYO_ORIENTACION, List.of("TIPO_ACOSO"), List.of())), List.of());
        var advice = record("Social, reiteración desconocida, sin resultados suficientes", service.compose(HarassmentType.SOCIAL, Recurrence.DESCONOCIDO, base,
                Map.of("observacionesRecientes", 0)));
        assertTrue(advice.isGeneradaPorIa());
        assertEquals(List.of(Kind.APOYO_ORIENTACION), advice.getRecomendaciones().stream().map(item -> item.getMedida()).toList());
    }

    @Test void withoutPrecedentsOnlyGivesGeneralGuidance() {
        var advice = record("Físico, no reiterado, sin precedentes", service.compose(HarassmentType.FISICO, Recurrence.NO,
                new Recommendations(List.of(), GENERAL), Map.of("observacionesRecientes", 0)));
        assertTrue(advice.isGeneradaPorIa());
        assertTrue(advice.getRecomendaciones().isEmpty());
    }

    private static Advice record(String scenario, Advice advice) {
        System.out.println("### " + scenario + "\nIA: " + advice.isGeneradaPorIa() + "\nResumen: " + advice.getResumen());
        advice.getRecomendaciones().forEach(item -> System.out.println("- " + item.getMedida() + ": " + item.getMotivo()));
        return advice;
    }
}
