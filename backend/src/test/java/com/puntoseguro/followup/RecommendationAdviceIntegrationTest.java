package com.puntoseguro.followup;

import com.puntoseguro.llm.LlmClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** HU12 (#60): recomendación redactada por el LLM a partir de Precedentes agregados y bucle de feedback. */
@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RecommendationAdviceIntegrationTest {
    private static final String SECRET_BASIS = "FundamentoReservadoConNombreLucia";
    private static final String SECRET_MEASURE = "DescripcionReservadaConNombreMarcos";
    private static final Pattern DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    @Container
    static final PostgreSQLContainer db = new PostgreSQLContainer("postgres:17");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", db::getJdbcUrl);
        registry.add("spring.datasource.username", db::getUsername);
        registry.add("spring.datasource.password", db::getPassword);
        registry.add("puntoseguro.jwt.secret", () -> "ZGV2ZWxvcG1lbnQtb25seS1jaGFuZ2UtdGhpcy1zZWNyZXQta2V5LTAx");
    }

    @LocalServerPort int port;
    @MockitoBean LlmClient llm;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = new JsonMapper();
    private String centre;
    private String teacher;
    private String student;
    private String guardian;
    private String teacherId;

    @BeforeEach
    void login() throws Exception {
        centre = login("centro");
        teacher = login("profesor");
        student = login("estudiante");
        guardian = login("tutor_legal");
        teacherId = request(200, "GET", "auth/me", null, teacher).path("id").asText();
    }

    @Test
    void llmOnlyReceivesAggregatedPrecedentsAndItsAdviceIsReturned() throws Exception {
        for (int i = 0; i < 3; i++) precedent("FISICO", "ENTREVISTA", "FAVORABLE");
        precedent("FISICO", "SUPERVISION", "SIN_MEJORA"); // grupo de un solo alumno: no puede llegar al LLM
        int current = student("NombreAlumnoActualReservado");
        int caseId = confirm(current, "FISICO", "SI", false);
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn("""
                {"resumen":"Orientación para el equipo del centro. La decisión corresponde al centro.",
                 "recomendaciones":[{"medida":"ENTREVISTA","motivo":"Coincide en tipo de acoso y reiteración; resultado favorable."}]}
                """);

        var advice = request(200, "POST", cases(current) + "/" + caseId + "/recommendations/advice", null, teacher);

        assertTrue(advice.path("generadaPorIa").asBoolean());
        assertEquals("ENTREVISTA", advice.path("recomendaciones").get(0).path("medida").asText());
        assertEquals(1, advice.path("precedentes").size());
        var message = ArgumentCaptor.forClass(String.class);
        verify(llm).generate(contains("Caso confirmado"), message.capture(), anyMap());
        String sent = message.getValue();
        assertTrue(sent.contains("\"medida\":\"ENTREVISTA\""), sent);
        for (String forbidden : new String[]{SECRET_BASIS, SECRET_MEASURE, "NombreAlumnoActualReservado",
                "Anterior", "SUPERVISION", "Ficticio"}) {
            assertFalse(sent.contains(forbidden), "No debe enviarse al LLM: " + forbidden);
        }
        assertFalse(DATE.matcher(sent).find(), "No debe enviarse ninguna fecha al LLM");
    }

    @Test
    void invalidOrUnavailableLlmFallsBackToAggregatedPrecedents() throws Exception {
        for (int i = 0; i < 3; i++) precedent("VERBAL", "SEGUIMIENTO", "FAVORABLE");
        int current = student("Actual");
        int caseId = confirm(current, "VERBAL", "SI", false);
        String advice = cases(current) + "/" + caseId + "/recommendations/advice";

        // Una medida que no está en los Precedentes no se acepta.
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn("""
                {"resumen":"Texto","recomendaciones":[{"medida":"SUPERVISION","motivo":"Inventada"}]}
                """);
        var invented = request(200, "POST", advice, null, teacher);
        assertFalse(invented.path("generadaPorIa").asBoolean());
        assertEquals("SEGUIMIENTO", invented.path("precedentes").get(0).path("medidaAplicada").asText());
        assertTrue(invented.path("recomendaciones").isEmpty());

        when(llm.generate(anyString(), anyString(), anyMap())).thenThrow(new IllegalStateException("caído"));
        var unavailable = request(200, "POST", advice, null, teacher);
        assertFalse(unavailable.path("generadaPorIa").asBoolean());
        assertEquals(1, unavailable.path("precedentes").size());
    }

    @Test
    void withoutPrecedentsOnlyGeneralGuidanceIsAccepted() throws Exception {
        int current = student("Actual");
        int caseId = confirm(current, "OTRO", "NO", false);
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn("""
                {"resumen":"No se han encontrado precedentes adecuados; se proponen pautas generales.","recomendaciones":[]}
                """);

        var advice = request(200, "POST", cases(current) + "/" + caseId + "/recommendations/advice", null, teacher);

        assertTrue(advice.path("generadaPorIa").asBoolean());
        assertTrue(advice.path("recomendaciones").isEmpty());
        assertTrue(advice.path("precedentes").isEmpty());
        assertFalse(advice.path("pautasGenerales").isEmpty());
    }

    @Test
    void decisionsAreRecordedAndAnAppliedRecommendationBecomesAMeasure() throws Exception {
        for (int i = 0; i < 3; i++) precedent("SOCIAL", "APOYO_ORIENTACION", "FAVORABLE");
        for (int i = 0; i < 3; i++) precedent("SOCIAL", "CONTACTO_FAMILIA", "DESCONOCIDO");
        int current = student("Actual");
        int caseId = confirm(current, "SOCIAL", "SI", false);
        String decisions = cases(current) + "/" + caseId + "/recommendations/decisions";

        var applied = request(201, "POST", decisions, decision("APOYO_ORIENTACION", "APLICADA", "Se deriva a orientación"), teacher);
        assertEquals(teacherId, applied.path("autor").path("id").asText());
        int measureId = applied.path("medidaRegistradaId").asInt();
        var measures = request(200, "GET", cases(current) + "/" + caseId + "/measures", null, teacher);
        assertEquals(measureId, measures.get(0).path("id").asInt());
        assertEquals("EN_SEGUIMIENTO", measures.get(0).path("estado").asText());
        assertEquals("Se deriva a orientación", measures.get(0).path("descripcion").asText());

        var discarded = request(201, "POST", decisions, decision("CONTACTO_FAMILIA", "DESCARTADA", "La familia ya colabora"), centre);
        assertTrue(discarded.path("medidaRegistradaId").isNull());
        assertEquals(2, request(200, "GET", decisions, null, teacher).size());

        request(409, "POST", decisions, decision("APOYO_ORIENTACION", "DESCARTADA", "Otra vez"), teacher);
        request(400, "POST", decisions, decision("SUPERVISION", "APLICADA", "No recomendada"), teacher);
        request(400, "POST", decisions, Map.of("medida", "ENTREVISTA", "decision", "APLICADA"), teacher);
        request(403, "POST", decisions, decision("APOYO_ORIENTACION", "APLICADA", "x"), student);
        request(403, "GET", decisions, null, guardian);
        request(403, "POST", cases(current) + "/" + caseId + "/recommendations/advice", null, guardian);
    }

    @Test
    void anAppliedRecommendationWithResultFeedsLaterRecommendations() throws Exception {
        // Tres alumnos con entrevista, pero solo dos con resultado favorable: no hay resultado que mostrar.
        precedent("CIBERACOSO", "ENTREVISTA", "FAVORABLE");
        precedent("CIBERACOSO", "ENTREVISTA", "FAVORABLE");
        precedent("CIBERACOSO", "ENTREVISTA", "DESCONOCIDO");
        int before = student("Antes");
        int beforeCase = confirm(before, "CIBERACOSO", "SI", false);
        assertTrue(outcomes(cases(before) + "/" + beforeCase + "/recommendations").isEmpty());

        // Un caso reutilizable aplica la Medida recomendada y, más tarde, registra que fue favorable...
        int helped = student("Atendido");
        int helpedCase = confirm(helped, "CIBERACOSO", "SI", true);
        var applied = request(201, "POST", cases(helped) + "/" + helpedCase + "/recommendations/decisions",
                decision("ENTREVISTA", "APLICADA", "Entrevista con el alumno"), teacher);
        String measures = cases(helped) + "/" + helpedCase + "/measures";
        var measure = request(200, "GET", measures, null, teacher).get(0);
        assertEquals(applied.path("medidaRegistradaId").asInt(), measure.path("id").asInt());
        request(200, "PUT", measures + "/" + measure.path("id").asInt(), Map.of("tipo", "ENTREVISTA",
                "descripcion", "Entrevista con el alumno", "estado", "FINALIZADA", "resultado", "FAVORABLE",
                "version", measure.path("version").asLong()), teacher);

        // ...y los casos posteriores ya ven que esa Medida tuvo resultado favorable en casos similares.
        int next = student("Siguiente");
        int nextCase = confirm(next, "CIBERACOSO", "SI", false);
        assertEquals(java.util.List.of("FAVORABLE"), outcomes(cases(next) + "/" + nextCase + "/recommendations"));
    }

    private java.util.List<String> outcomes(String path) throws Exception {
        var groups = request(200, "GET", path, null, teacher).path("precedentes");
        assertEquals(1, groups.size());
        var result = new java.util.ArrayList<String>();
        for (var value : groups.get(0).path("resultadosObservados")) result.add(value.asText());
        return result;
    }

    /** Crea un alumno anterior con un Caso confirmado reutilizable y una Medida aplicada con resultado. */
    private void precedent(String type, String kind, String outcome) throws Exception {
        int id = student("Anterior");
        int caseId = confirm(id, type, "SI", true);
        request(201, "POST", cases(id) + "/" + caseId + "/measures", Map.of("tipo", kind, "descripcion", SECRET_MEASURE,
                "estado", "FINALIZADA", "resultado", outcome), centre);
    }

    private int student(String name) throws Exception {
        int id = request(201, "POST", "students", Map.of("nombre", name, "apellidos", "Ficticio"), centre).path("id").asInt();
        request(204, "PUT", "students/" + id + "/teachers/" + teacherId, null, centre);
        return id;
    }

    private int confirm(int studentId, String type, String recurrence, boolean reusable) throws Exception {
        return request(201, "POST", cases(studentId), Map.of("tipo", type, "reiteracion", recurrence,
                "fundamento", SECRET_BASIS, "reutilizable", reusable), centre).path("id").asInt();
    }

    private Map<String, ?> decision(String kind, String decision, String observation) {
        return Map.of("medida", kind, "decision", decision, "observacion", observation);
    }

    private String cases(int studentId) {
        return "students/" + studentId + "/confirmed-cases";
    }

    private String login(String role) throws Exception {
        return request(200, "POST", "auth/login", Map.of("email", role + "@puntoseguro.local", "password", "puntoseguro"), null)
                .path("accessToken").asText();
    }

    private JsonNode request(int status, String method, String path, Object body, String token) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/" + path))
                .header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        var payload = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        var response = client.send(builder.method(method, payload).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), method + " " + path + " " + response.body());
        return response.body().isEmpty() ? null : json.readTree(response.body());
    }
}
