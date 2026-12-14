package com.puntoseguro.report;

import com.puntoseguro.llm.LlmClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Contrato HTTP de chat, persistencia y alertas de HU05 con datos ficticios. */
@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReportIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:17");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry p) {
        p.add("spring.datasource.url", db::getJdbcUrl);
        p.add("spring.datasource.username", db::getUsername);
        p.add("spring.datasource.password", db::getPassword);
        p.add("puntoseguro.jwt.secret", () -> "ZGV2ZWxvcG1lbnQtb25seS1jaGFuZ2UtdGhpcy1zZWNyZXQta2V5LTAx");
    }

    @TestConfiguration
    static class FakeLlmConfiguration {
        @Bean
        @Primary
        LlmClient fakeLlm() {
            return (system, message, schema) -> system.contains("Formato de respuesta para la API")
                    ? "{\"respuesta\":\"Puedes acompañar a la persona afectada y contárselo a un adulto de confianza.\",\"puedeContinuar\":true}"
                    : "{\"esAcoso\":\"SI\",\"tipoAcoso\":\"FISICO\",\"relacionInformante\":\"TESTIGO\",\"reiteracion\":\"SI\",\"nivelUrgencia\":\"PREOCUPANTE\",\"resumen\":\"Un alumno cuenta que a Hugo le empujan en el recreo.\",\"indicios\":[\"a mi compañero Hugo le empujan\"]}";
        }
    }

    @LocalServerPort int port;
    final HttpClient client = HttpClient.newHttpClient();
    final JsonMapper json = new JsonMapper();

    HttpResponse<String> call(String method, String path, String body, String token) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/" + path))
                .header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        var request = builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    String login(String role) throws Exception {
        var response = call("POST", "auth/login", "{\"email\":\"" + role + "@puntoseguro.local\",\"password\":\"puntoseguro\"}", null);
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).get("accessToken").asText();
    }

    @Test
    void witnessCanChatSubmitReportAndCentreReceivesPendingAlert() throws Exception {
        String student = login("estudiante");
        String teacher = login("profesor");
        String centre = login("centro");
        String conversation = "{\"conversacion\":[{\"rol\":\"ALUMNO\",\"texto\":\"A mi compañero Hugo le empujan en el recreo casi todos los días.\"}]}";

        var beforeChat = call("GET", "alerts", null, centre);
        assertEquals(200, beforeChat.statusCode(), beforeChat.body());

        var chat = call("POST", "reports/chat", conversation, student);
        assertEquals(200, chat.statusCode(), chat.body());
        assertTrue(json.readTree(chat.body()).get("respuesta").asText().contains("persona afectada"));

        var afterChat = call("GET", "alerts", null, centre);
        assertEquals(200, afterChat.statusCode(), afterChat.body());
        assertEquals(json.readTree(beforeChat.body()), json.readTree(afterChat.body()));

        var created = call("POST", "reports", conversation, student);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode report = json.readTree(created.body());
        int reportId = report.get("id").asInt();
        assertEquals("PENDIENTE_REVISION", report.get("estadoRevision").asText());
        assertEquals("TESTIGO", report.get("categorizacion").get("relacionInformante").asText());
        assertEquals(1, report.get("conversacion").size());

        var centreAlerts = call("GET", "alerts", null, centre);
        assertEquals(200, centreAlerts.statusCode(), centreAlerts.body());
        List<JsonNode> matchingAlerts = new ArrayList<>();
        for (JsonNode candidate : json.readTree(centreAlerts.body())) {
            if (candidate.path("reportId").asInt() == reportId) {
                matchingAlerts.add(candidate);
            }
        }
        assertEquals(1, matchingAlerts.size(), centreAlerts.body());
        JsonNode alert = matchingAlerts.get(0);
        assertEquals("PENDIENTE_REVISION", alert.get("estado").asText());
        assertEquals("PREOCUPANTE", alert.get("nivelUrgencia").asText());

        var teacherAlerts = call("GET", "alerts", null, teacher);
        assertEquals(200, teacherAlerts.statusCode(), teacherAlerts.body());
        assertEquals(json.readTree(centreAlerts.body()), json.readTree(teacherAlerts.body()));

        var studentAlerts = call("GET", "alerts", null, student);
        assertEquals(403, studentAlerts.statusCode(), studentAlerts.body());
        var centreReport = call("GET", "reports/" + reportId, null, centre);
        assertEquals(200, centreReport.statusCode(), centreReport.body());
        JsonNode savedReport = json.readTree(centreReport.body());
        assertEquals(reportId, savedReport.get("id").asInt());
        assertEquals(report.get("conversacion"), savedReport.get("conversacion"));
        assertEquals(report.get("categorizacion"), savedReport.get("categorizacion"));
        assertEquals(report.get("estadoRevision"), savedReport.get("estadoRevision"));

        String guardian = login("tutor_legal");
        assertEquals(403, call("GET", "alerts", null, guardian).statusCode());
        assertEquals(403, call("GET", "reports", null, guardian).statusCode());
        assertEquals(403, call("GET", "reports/" + reportId, null, guardian).statusCode());
    }

    @Test
    void onlyStudentsCanSubmitPersistedReports() throws Exception {
        String teacher = login("profesor");
        assertEquals(403, call("POST", "reports", "{\"conversacion\":[{\"rol\":\"ALUMNO\",\"texto\":\"Texto ficticio\"}]}", teacher).statusCode());
    }
}
