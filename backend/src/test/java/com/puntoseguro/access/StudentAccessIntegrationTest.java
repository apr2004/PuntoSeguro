package com.puntoseguro.access;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** HTTP contract tests for HU06 roles, tutor links, and student data access. */
@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentAccessIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:17");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", db::getJdbcUrl);
        properties.add("spring.datasource.username", db::getUsername);
        properties.add("spring.datasource.password", db::getPassword);
        properties.add("puntoseguro.jwt.secret", () -> "ZGV2ZWxvcG1lbnQtb25seS1jaGFuZ2UtdGhpcy1zZWNyZXQta2V5LTAx");
    }

    private static final String PASSWORD = "puntoseguro";
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = new JsonMapper();

    @LocalServerPort
    private int port;

    private HttpResponse<String> call(String method, String path, String body, String token) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/" + path))
                .header("Content-Type", "application/json");
        if (token != null) request.header("Authorization", "Bearer " + token);
        var publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body);
        return client.send(request.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String login(String email) throws Exception {
        var response = call("POST", "auth/login", "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}", null);
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).get("accessToken").asText();
    }

    private String userId(String token) throws Exception {
        var response = call("GET", "auth/me", null, token);
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).get("id").asText();
    }

    private String createAccount() throws Exception {
        String email = "issue29-" + UUID.randomUUID() + "@puntoseguro.local";
        var response = call("POST", "auth/register",
                "{\"nombre\":\"Cuenta ficticia\",\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}", null);
        assertEquals(201, response.statusCode(), response.body());
        return email;
    }

    private int createStudent(String centreToken, String name) throws Exception {
        var response = call("POST", "students",
                "{\"nombre\":\"" + name + "\",\"apellidos\":\"Ficticio\",\"curso\":\"1 ESO\",\"grupo\":\"A\"}", centreToken);
        assertEquals(201, response.statusCode(), response.body());
        return json.readTree(response.body()).get("id").asInt();
    }

    @Test
    void centreCanAssignEveryRoleAndChangingRoleInvalidatesThePreviousSession() throws Exception {
        String centreToken = login("centro@puntoseguro.local");
        String accountEmail = createAccount();
        String oldToken = login(accountEmail);
        String accountId = userId(oldToken);

        for (String role : new String[]{"CENTRO", "PROFESOR", "ESTUDIANTE", "TUTOR_LEGAL"}) {
            var changed = call("PUT", "users/" + accountId + "/role", "{\"role\":\"" + role + "\"}", centreToken);
            assertEquals(204, changed.statusCode(), changed.body());
            assertEquals(401, call("GET", "auth/me", null, oldToken).statusCode());

            oldToken = login(accountEmail);
            var current = call("GET", "auth/me", null, oldToken);
            assertEquals(200, current.statusCode(), current.body());
            assertEquals(role, json.readTree(current.body()).get("role").asText());
        }

        assertNotEquals(userId(centreToken), accountId);
    }

    @Test
    void eachRoleCanReadOnlyTheStudentsAllowedByItsRoleAndLinks() throws Exception {
        String centreToken = login("centro@puntoseguro.local");
        String teacherToken = login("profesor@puntoseguro.local");
        String studentToken = login("estudiante@puntoseguro.local");
        String tutorToken = login("tutor_legal@puntoseguro.local");
        String studentAccountId = userId(studentToken);
        String tutorAccountId = userId(tutorToken);
        String teacherAccountId = userId(teacherToken);

        int firstStudent = createStudent(centreToken, "Lucía");
        int secondStudent = createStudent(centreToken, "Mario");
        int unrelatedStudent = createStudent(centreToken, "Nora");

        assertEquals(204, call("PUT", "students/" + firstStudent + "/links/" + studentAccountId, null, centreToken).statusCode());
        assertEquals(204, call("PUT", "students/" + firstStudent + "/links/" + tutorAccountId, null, centreToken).statusCode());
        assertEquals(204, call("PUT", "students/" + secondStudent + "/links/" + tutorAccountId, null, centreToken).statusCode());
        assertEquals(204, call("PUT", "students/" + firstStudent + "/teachers/" + teacherAccountId, null, centreToken).statusCode());

        assertEquals(200, call("GET", "students/" + firstStudent, null, centreToken).statusCode());
        assertEquals(200, call("GET", "students/" + unrelatedStudent, null, centreToken).statusCode());

        assertEquals(200, call("GET", "students/" + firstStudent, null, teacherToken).statusCode());
        assertEquals(403, call("GET", "students/" + secondStudent, null, teacherToken).statusCode());
        assertEquals(200, call("GET", "students/" + firstStudent + "/grades", null, studentToken).statusCode());
        assertEquals(403, call("GET", "students/" + secondStudent, null, studentToken).statusCode());

        for (int linkedStudent : new int[]{firstStudent, secondStudent}) {
            assertEquals(200, call("GET", "students/" + linkedStudent, null, tutorToken).statusCode());
        }
        assertEquals(403, call("GET", "students/" + unrelatedStudent, null, tutorToken).statusCode());

        assertEquals(204, call("DELETE", "students/" + firstStudent + "/links/" + tutorAccountId, null, centreToken).statusCode());
        assertEquals(403, call("GET", "students/" + firstStudent, null, tutorToken).statusCode());
        assertEquals(200, call("GET", "students/" + secondStudent, null, tutorToken).statusCode());
    }

    @Test
    void onlyCentreCanChangeRolesAndManageStudentLinks() throws Exception {
        String centreToken = login("centro@puntoseguro.local");
        String teacherToken = login("profesor@puntoseguro.local");
        String studentToken = login("estudiante@puntoseguro.local");
        String tutorToken = login("tutor_legal@puntoseguro.local");
        String studentAccountId = userId(studentToken);
        String tutorAccountId = userId(tutorToken);
        int student = createStudent(centreToken, "Irene");
        String rolePath = "users/" + studentAccountId + "/role";
        String linkPath = "students/" + student + "/links/" + tutorAccountId;

        for (String token : new String[]{teacherToken, studentToken, tutorToken}) {
            assertEquals(403, call("PUT", rolePath, "{\"role\":\"PROFESOR\"}", token).statusCode());
            assertEquals(403, call("PUT", linkPath, null, token).statusCode());
            assertEquals(403, call("DELETE", linkPath, null, token).statusCode());
            assertEquals(403, call("GET", "users", null, token).statusCode());
            assertEquals(403, call("GET", "students/" + student + "/links", null, token).statusCode());
        }
    }
}
