package com.puntoseguro.followup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FollowUpIntegrationTest {
    @Container static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:17");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", db::getJdbcUrl);
        registry.add("spring.datasource.username", db::getUsername);
        registry.add("spring.datasource.password", db::getPassword);
        registry.add("puntoseguro.jwt.secret", () -> "ZGV2ZWxvcG1lbnQtb25seS1jaGFuZ2UtdGhpcy1zZWNyZXQta2V5LTAx");
    }

    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = new JsonMapper();
    private String centre;
    private String teacher;
    private String student;
    private String guardian;
    private String centreId;
    private String teacherId;

    @BeforeEach
    void login() throws Exception {
        centre = login("centro");
        teacher = login("profesor");
        student = login("estudiante");
        guardian = login("tutor_legal");
        centreId = request(200, "GET", "auth/me", null, centre).path("id").asText();
        teacherId = request(200, "GET", "auth/me", null, teacher).path("id").asText();
    }

    @Test
    void dropoutAlertsCountDistinctUnexcusedDaysAndOnlyExplicitObservationSignals() throws Exception {
        int assigned = createStudent("Asignado");
        int unassigned = createStudent("Sin asignar");
        assign(assigned);
        var today = LocalDate.now(ZoneOffset.UTC);

        for (int id : List.of(assigned, unassigned)) {
            addAbsence(id, today.minusDays(1), "Falta");
            addAbsence(id, today.minusDays(1), "Falta");
            addAbsence(id, today.minusDays(2), "Falta");
            addAbsence(id, today.minusDays(3), "Falta justificada");
            addAbsence(id, today.minusDays(30), "Falta");
            addAbsence(id, today.plusDays(1), "Falta");
            addGrade(id, today, 4, "Evaluación ficticia");
            addGrade(id, today.minusDays(30), 2, "Evaluación antigua");
        }
        request(201, "POST", observations(assigned), Map.of("texto", "Observación de seguimiento"), teacher);
        assertTrue(alertIds(teacher).isEmpty(), "Datos insuficientes, sin una observación marcada");

        addAbsence(assigned, today.minusDays(4), "Falta");
        addGrade(assigned, today.minusDays(1), 3, "Otra evaluación");
        addAbsence(unassigned, today.minusDays(4), "Falta");
        addGrade(unassigned, today.minusDays(1), 3, "Otra evaluación");

        var note = request(201, "POST", observations(assigned),
                Map.of("texto", "Posible desvinculación", "indicioAbandono", true), teacher);
        var teacherAlerts = request(200, "GET", "dropout-alerts", null, teacher);
        assertEquals(1, teacherAlerts.size());
        var alert = teacherAlerts.get(0);
        assertEquals(assigned, alert.path("alumnoId").asInt());
        assertEquals(30, alert.path("diasAnalizados").asInt());
        assertEquals(3, alert.path("factores").size());
        assertEquals("FALTAS_INJUSTIFICADAS", alert.path("factores").get(0).path("tipo").asText());
        assertEquals(3, alert.path("factores").get(0).path("valor").asInt());
        assertEquals(3.5, alert.path("factores").get(1).path("valor").asDouble());
        assertEquals("OBSERVACIONES_MARCADAS", alert.path("factores").get(2).path("tipo").asText());
        assertTrue(alertIds(centre).containsAll(List.of(assigned, unassigned)));

        var notePath = observations(assigned) + "/" + note.path("id").asInt();
        var legacyEdit = request(200, "PUT", notePath, Map.of("texto", "Sin cambiar el indicador"), teacher);
        assertTrue(legacyEdit.path("indicioAbandono").asBoolean());
        request(200, "PUT", notePath, Map.of("texto", "Cerrado", "indicioAbandono", false), teacher);
        var versions = request(200, "GET", notePath + "/history", null, teacher);
        assertTrue(versions.get(0).path("indicioAbandono").asBoolean());
        assertFalse(versions.get(2).path("indicioAbandono").asBoolean());
        assertEquals(2, request(200, "GET", "dropout-alerts", null, teacher).get(0).path("factores").size());
        request(403, "GET", "dropout-alerts", null, student);
        request(403, "GET", "dropout-alerts", null, guardian);
        request(401, "GET", "dropout-alerts", null, null);
    }

    @Test
    void caseAndMeasureKeepCreationApplicationAndEveryVersion() throws Exception {
        int assigned = createStudent("Seguimiento");
        int other = createStudent("Otro estudiante");
        assign(assigned);
        var cases = cases(assigned);
        var caseBody = confirmedCase("VERBAL", "SI", false);
        request(403, "POST", cases, caseBody, teacher);
        var confirmed = request(201, "POST", cases, caseBody, centre);
        int caseId = confirmed.path("id").asInt();
        assertEquals(centreId, confirmed.path("autor").path("id").asText());
        var casePath = cases + "/" + caseId;
        String measures = casePath + "/measures";
        request(404, "GET", cases(other) + "/" + caseId + "/measures", null, centre);
        request(403, "GET", cases(other), null, teacher);
        request(403, "GET", cases, null, student);
        request(403, "GET", casePath + "/recommendations", null, guardian);

        request(400, "POST", measures, measure("PENDIENTE", "FAVORABLE"), teacher);
        var created = request(201, "POST", measures, measure("PENDIENTE", "DESCONOCIDO"), teacher);
        assertEquals(teacherId, created.path("autor").path("id").asText());
        assertTrue(created.path("fechaAplicacion").isNull());
        String measurePath = measures + "/" + created.path("id").asInt();
        long first = created.path("version").asLong();
        var update = Map.of("tipo", "ENTREVISTA", "descripcion", "Entrevista realizada", "estado", "EN_SEGUIMIENTO",
                "resultado", "DESCONOCIDO", "version", first);
        var applied = request(200, "PUT", measurePath, update, centre);
        assertEquals(teacherId, applied.path("autor").path("id").asText());
        assertEquals(centreId, applied.path("aplicadoPor").path("id").asText());
        assertTrue(applied.hasNonNull("fechaAplicacion"));
        assertEquals(created.path("fechaCreacion"), applied.path("fechaCreacion"));
        request(409, "PUT", measurePath, update, centre);

        var finalUpdate = Map.of("tipo", "ENTREVISTA", "descripcion", "Se cierra con mejora", "estado", "FINALIZADA",
                "resultado", "FAVORABLE", "version", applied.path("version").asLong());
        var closed = request(200, "PUT", measurePath, finalUpdate, teacher);
        assertEquals(applied.path("fechaAplicacion"), closed.path("fechaAplicacion"));
        assertEquals(centreId, closed.path("aplicadoPor").path("id").asText());

        var versions = request(200, "GET", measurePath + "/history", null, teacher);
        assertEquals(3, versions.size());
        assertEquals("PENDIENTE", versions.get(0).path("estado").asText());
        assertEquals(teacherId, versions.get(0).path("editor").path("id").asText());
        assertEquals(centreId, versions.get(1).path("editor").path("id").asText());
        assertEquals("Entrevista realizada", versions.get(1).path("descripcion").asText());
        assertEquals("FAVORABLE", versions.get(2).path("resultado").asText());

        request(204, "DELETE", "students/" + assigned + "/teachers/" + teacherId, null, centre);
        request(403, "GET", measurePath + "/history", null, teacher);
    }

    @Test
    void precedentsOnlyShareAggregatedCategoriesAndEligibleOutcomes() throws Exception {
        int first = createStudent("Anterior uno");
        int second = createStudent("Anterior dos");
        int third = createStudent("Anterior tres");
        int excluded = createStudent("Anterior excluido");
        int current = createStudent("Caso actual");
        int noMatches = createStudent("Sin coincidencias");

        createPrecedent(first, true, "FAVORABLE");
        createPrecedent(first, true, "FAVORABLE");
        createPrecedent(second, true, "FAVORABLE");
        createPrecedent(third, true, "FAVORABLE");
        createPrecedent(third, true, "SIN_MEJORA");
        createPrecedent(excluded, false, "SIN_MEJORA");
        createPrecedent(current, true, "SIN_MEJORA");

        assign(current);
        assign(noMatches);
        var caseId = request(201, "POST", cases(current), confirmedCase("CIBERACOSO", "SI", false), centre)
                .path("id").asInt();
        var recommendations = request(200, "GET", cases(current) + "/" + caseId + "/recommendations", null, teacher);
        var groups = recommendations.path("precedentes");
        assertEquals(1, groups.size());
        assertEquals("ENTREVISTA", groups.get(0).path("medidaAplicada").asText());
        assertEquals(json.readTree("[\"TIPO_ACOSO\",\"REITERACION\"]"), groups.get(0).path("coincidencias"));
        assertEquals(json.readTree("[\"FAVORABLE\"]"), groups.get(0).path("resultadosObservados"));
        assertEquals(3, groups.get(0).size(), "Sin campos que identifiquen los casos anteriores");
        assertFalse(recommendations.toString().contains("Reservado"));
        assertTrue(recommendations.path("pautasGenerales").isEmpty());

        int unmatchedId = request(201, "POST", cases(noMatches), confirmedCase("SOCIAL", "NO", false), centre)
                .path("id").asInt();
        var fallback = request(200, "GET", cases(noMatches) + "/" + unmatchedId + "/recommendations", null, teacher);
        assertTrue(fallback.path("precedentes").isEmpty());
        assertFalse(fallback.path("pautasGenerales").isEmpty());
    }

    private List<Integer> alertIds(String token) throws Exception {
        var ids = new ArrayList<Integer>();
        for (var item : request(200, "GET", "dropout-alerts", null, token)) ids.add(item.path("alumnoId").asInt());
        return ids;
    }

    private int createStudent(String name) throws Exception {
        return request(201, "POST", "students", Map.of("nombre", name, "apellidos", "Ficticio"), centre)
                .path("id").asInt();
    }

    private void assign(int studentId) throws Exception {
        request(204, "PUT", "students/" + studentId + "/teachers/" + teacherId, null, centre);
    }

    private void createPrecedent(int studentId, boolean reusable, String outcome) throws Exception {
        var confirmed = request(201, "POST", cases(studentId), confirmedCase("CIBERACOSO", "SI", reusable), centre);
        request(201, "POST", cases(studentId) + "/" + confirmed.path("id").asInt() + "/measures",
                measure("FINALIZADA", outcome), centre);
    }

    private void addAbsence(int studentId, LocalDate day, String name) {
        jdbc.update("""
                INSERT INTO asistencia (id_alumno, id_tipo_asistencia, id_plataforma_origen, dia)
                SELECT ?, t.id, p.id, ? FROM tipo_asistencia t, plataforma_origen p
                WHERE t.nombre = ? AND p.nombre = 'Manual'
                """, studentId, day, name);
    }

    private void addGrade(int studentId, LocalDate day, int grade, String evaluation) {
        jdbc.update("""
                INSERT INTO calificacion (id_alumno, id_asignatura, id_plataforma_origen, fecha, nota, evaluacion)
                SELECT ?, a.id, p.id, ?, ?, ? FROM asignatura a, plataforma_origen p
                WHERE a.nombre = 'Matemáticas' AND p.nombre = 'Manual'
                """, studentId, day, grade, evaluation);
    }

    private Map<String, ?> confirmedCase(String type, String recurrence, boolean reusable) {
        return Map.of("tipo", type, "reiteracion", recurrence, "fundamento", "Reservado al seguimiento",
                "reutilizable", reusable);
    }

    private Map<String, ?> measure(String status, String outcome) {
        return Map.of("tipo", "ENTREVISTA", "descripcion", "Reservado a la medida", "estado", status, "resultado", outcome);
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

    private String cases(int studentId) {
        return "students/" + studentId + "/confirmed-cases";
    }

    private String observations(int studentId) {
        return "students/" + studentId + "/observations";
    }
}
