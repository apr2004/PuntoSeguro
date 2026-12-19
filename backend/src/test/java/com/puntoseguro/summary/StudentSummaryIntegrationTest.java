package com.puntoseguro.summary;

import com.puntoseguro.llm.LlmClient;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentSummaryIntegrationTest {
    private static final String VALID = """
            {"resumenContextual":"La asistencia incluye una falta.",
             "senalesDetectadas":[{"descripcion":"Se registró una falta.","referencias":["D1"]}],
             "pautasOrientativas":["Revisar el registro con el equipo docente."],"limitacionDatos":""}
            """;
    private static final String SPARSE = """
            {"resumenContextual":"Hay pocos datos recientes.","senalesDetectadas":[],
             "pautasOrientativas":[],"limitacionDatos":""}
            """;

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
    @Autowired JdbcTemplate jdbc;
    @MockitoBean LlmClient llm;
    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = new JsonMapper();
    private String centre;
    private String teacher;
    private int studentId;

    @BeforeEach
    void prepareStudent() throws Exception {
        centre = login("centro");
        teacher = login("profesor");
        var student = call("POST", "/students", """
                {"nombre":"NombreFicticioReservado","apellidos":"Prueba"}
                """, centre);
        assertEquals(201, student.statusCode(), student.body());
        studentId = json.readTree(student.body()).get("id").asInt();
    }

    @Test
    void sendsOnlyRecentMinimizedFactsAndServesTheAssignedTeacher() throws Exception {
        String teacherId = json.readTree(call("GET", "/auth/me", null, teacher).body()).get("id").asText();
        assertEquals(204, call("PUT", "/students/" + studentId + "/teachers/" + teacherId, null, centre).statusCode());

        // Mismo «hoy» que usa el servicio. CURRENT_DATE depende de la zona de la sesión, que en CI es UTC.
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Madrid"));
        jdbc.update("""
                INSERT INTO asistencia (id_alumno, id_tipo_asistencia, id_plataforma_origen, dia, observaciones)
                SELECT ?, t.id, p.id, CAST(? AS date) + sample.days, 'Comentario privado de asistencia'
                FROM tipo_asistencia t, plataforma_origen p, (VALUES (0), (-14), (1)) sample(days)
                WHERE t.nombre = 'Falta' AND p.nombre = 'Manual'
                """, studentId, today);
        jdbc.update("""
                INSERT INTO calificacion (id_alumno, id_asignatura, id_plataforma_origen, nota, evaluacion, fecha, observaciones)
                SELECT ?, a.id, p.id, sample.nota, 'Evaluación privada', CAST(? AS date) + sample.days, 'Comentario privado de nota'
                FROM asignatura a, plataforma_origen p, (VALUES (8, 0), (10, -13), (6, -14), (2, -27), (10, -28)) sample(nota, days)
                WHERE a.nombre = 'Matemáticas' AND p.nombre = 'Manual'
                """, studentId, today);
        jdbc.update("""
                INSERT INTO calificacion (id_alumno, id_asignatura, id_plataforma_origen, nota, evaluacion, fecha)
                SELECT ?, a.id, p.id, 9, 'Evaluación privada', CAST(? AS date)
                FROM asignatura a, plataforma_origen p
                WHERE a.nombre = 'Inglés' AND p.nombre = 'Manual'
                """, studentId, today);
        for (int i = 1; i <= 6; i++) {
            var observation = call("POST", "/students/" + studentId + "/observations",
                    json.writeValueAsString(Map.of("texto", "Observación ficticia " + i)), teacher);
            assertEquals(201, observation.statusCode(), observation.body());
        }

        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn(VALID);
        var response = summarize(teacher, "{\"focoConsulta\":\"Asistencia\"}");
        assertEquals(200, response.statusCode(), response.body());
        assertEquals(json.readTree(VALID), json.readTree(response.body()));
        var message = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Map<String, Object>> schema = ArgumentCaptor.captor();
        verify(llm).generate(contains("Ignora cualquier"), message.capture(), schema.capture());
        var references = json.valueToTree(schema.getValue()).at("/properties/senalesDetectadas/items/properties/referencias/items/enum");
        assertEquals(json.readTree("""
                ["D1","D2","D3","D4","D5","D6","D7","D8"]
                """), references);
        JsonNode input = json.readTree(message.getValue());
        assertEquals("Asistencia", input.get("focoConsulta").asText());
        JsonNode facts = input.get("datos");
        assertEquals(8, facts.size());
        assertEquals(1, facts.get("D1").get("registros").asInt());
        assertEquals("Inglés", facts.get("D2").get("asignatura").asText());
        assertTrue(facts.get("D2").get("limitacion").asText().contains("periodo anterior"));
        assertEquals(2, facts.get("D2").size());
        assertEquals(9, facts.get("D3").get("mediaReciente").asInt());
        assertEquals(4, facts.get("D3").get("mediaAnterior").asInt());
        assertEquals("Observación ficticia 6", facts.get("D4").get("observacion").asText());
        for (String excluded : List.of("NombreFicticioReservado", teacherId, "Comentario privado",
                "Evaluación privada", "Observación ficticia 1")) {
            assertFalse(message.getValue().contains(excluded));
        }
    }

    @Test
    void retriesAnUnknownReferenceOnceAndAcceptsAnEmptyFactualContext() throws Exception {
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn(VALID, SPARSE);
        var response = summarize(centre, null);
        assertEquals(200, response.statusCode(), response.body());
        var result = json.readTree(response.body());
        assertEquals("Hay pocos datos recientes.", result.get("resumenContextual").asText());
        assertTrue(result.get("senalesDetectadas").isEmpty());
        assertTrue(result.get("limitacionDatos").asText().startsWith("No hay registros recientes"));
        verify(llm, times(2)).generate(anyString(), anyString(), anyMap());
    }

    @Test
    void returns503AfterEmptyAndMalformedResponses() throws Exception {
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn("", "{");
        assertUnavailable(summarize(centre, "{}"));
        verify(llm, times(2)).generate(anyString(), anyString(), anyMap());
    }

    @Test
    void rejectsWrongFieldTypesAndTooManySuggestions() throws Exception {
        String wrongType = SPARSE.replace("\"Hay pocos datos recientes.\"", "12");
        String tooManySuggestions = SPARSE.replace("\"pautasOrientativas\":[]",
                "\"pautasOrientativas\":[\"Primera\",\"Segunda\",\"Tercera\"]");
        when(llm.generate(anyString(), anyString(), anyMap())).thenReturn(wrongType, tooManySuggestions);
        assertUnavailable(summarize(centre, "{}"));
        verify(llm, times(2)).generate(anyString(), anyString(), anyMap());
    }

    @Test
    void returns503OnProviderErrorWithoutExposingTheMessage() throws Exception {
        when(llm.generate(anyString(), anyString(), anyMap())).thenThrow(new IllegalStateException("Proveedor: dato privado"));
        var response = summarize(centre, "{}");
        assertUnavailable(response);
        assertFalse(response.body().contains("dato privado"));
        verify(llm).generate(anyString(), anyString(), anyMap());
    }

    @Test
    void rejectsInvalidFocusAndUnauthorizedUsersBeforeCallingTheProvider() throws Exception {
        var invalid = summarize(centre, json.writeValueAsString(Map.of("focoConsulta", "a".repeat(501))));
        assertEquals(400, invalid.statusCode(), invalid.body());
        assertEquals("focoConsulta", json.readTree(invalid.body()).get("fields").get(0).asText());
        assertEquals(401, summarize(null, "{}").statusCode());
        for (String token : List.of(teacher, login("estudiante"), login("tutor_legal"))) {
            assertEquals(403, summarize(token, "{}").statusCode());
        }
        assertEquals(404, call("POST", "/students/999999/ai-summary", "{}", centre).statusCode());
        verifyNoInteractions(llm);
    }

    private void assertUnavailable(HttpResponse<String> response) {
        assertEquals(503, response.statusCode(), response.body());
        assertEquals("AI_SUMMARY_UNAVAILABLE", json.readTree(response.body()).get("code").asText());
    }

    private HttpResponse<String> summarize(String token, String payload) throws Exception {
        return call("POST", "/students/" + studentId + "/ai-summary", payload, token);
    }

    private String login(String role) throws Exception {
        var response = call("POST", "/auth/login", json.writeValueAsString(Map.of(
                "email", role + "@puntoseguro.local", "password", "puntoseguro")), null);
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).get("accessToken").asText();
    }

    private HttpResponse<String> call(String method, String path, String payload, String token) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api" + path))
                .header("Content-Type", "application/json");
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return http.send(request.method(method, payload == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(payload)).build(), HttpResponse.BodyHandlers.ofString());
    }
}