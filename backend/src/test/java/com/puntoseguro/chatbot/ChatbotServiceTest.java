package com.puntoseguro.chatbot;

import com.puntoseguro.dto.ChatResponse;
import com.puntoseguro.dto.ReportMessage;
import com.puntoseguro.entity.enums.MessageRole;
import com.puntoseguro.llm.LlmClient;
import com.puntoseguro.service.ChatbotService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ChatbotServiceTest {
    @Test
    void answersAReportAboutAnotherPersonWithoutAssumingTheInformantIsAffected() {
        LlmClient fake = (system, message, schema) -> {
            assertTrue(system.contains("No des por hecho que le pasa a él o a ella"));
            assertTrue(message.contains("A mi compañero Hugo le empujan"));
            assertEquals(Map.of("type", "string"), ((Map<?, ?>) schema.get("properties")).get("respuesta"));
            return "{\"respuesta\":\"Has hecho bien en contarlo. Puedes acompañar a Hugo y avisar a un adulto de confianza.\",\"puedeContinuar\":true}";
        };
        ChatbotService service = new ChatbotService(fake, new JsonMapper(),
                Validation.buildDefaultValidatorFactory().getValidator());

        ChatResponse response = service.reply(List.of(
                new ReportMessage(MessageRole.ALUMNO, "A mi compañero Hugo le empujan.")));

        assertEquals("Has hecho bien en contarlo. Puedes acompañar a Hugo y avisar a un adulto de confianza.", response.getRespuesta());
        assertTrue(response.getPuedeContinuar());
    }

    @Test
    void asksTheModelToStateUncertaintyForAnIsolatedIncident() {
        LlmClient fake = (system, message, schema) -> {
            assertTrue(system.contains("Con lo que has observado no se puede saber si es acoso"));
            assertTrue(system.contains("No concluyas que existe acoso a partir de una discusión aislada"));
            assertTrue(message.contains("dos alumnos discutir y uno se fue llorando"));
            return "{\"respuesta\":\"El acoso puede ser difícil de ver. Cuéntaselo a un profesor.\",\"puedeContinuar\":true}";
        };
        ChatbotService service = new ChatbotService(fake, new JsonMapper(),
                Validation.buildDefaultValidatorFactory().getValidator());

        ChatResponse response = service.reply(List.of(
                new ReportMessage(MessageRole.ALUMNO, "Vi a dos alumnos discutir y uno se fue llorando. ¿Es acoso?")));

        assertTrue(response.getRespuesta().startsWith("Con lo que cuentas no se puede saber si es acoso"));
        assertTrue(response.getRespuesta().contains("Entiendo que te preocupe lo que viste"));
        assertTrue(response.getRespuesta().contains("Una discusión y que alguien se vaya llorando"));
        assertTrue(response.getRespuesta().contains("preguntarle cómo está y escucharle"), "Paso concreto para apoyar a la otra persona");
        assertTrue(response.getRespuesta().contains("no bastan para saber qué ocurrió"));
    }

    @Test
    void doesNotApplyIsolatedIncidentGuardWhenTheStudentDescribesRepeatedBullying() {
        LlmClient fake = (system, message, schema) -> "{\"respuesta\":\"Entiendo que te preocupe. Cuéntaselo al centro.\",\"puedeContinuar\":true}";
        ChatbotService service = new ChatbotService(fake, new JsonMapper(),
                Validation.buildDefaultValidatorFactory().getValidator());

        ChatResponse response = service.reply(List.of(new ReportMessage(MessageRole.ALUMNO,
                "Todos los días discuten conmigo y me voy llorando. No sé si es acoso.")));

        assertEquals("Entiendo que te preocupe. Cuéntaselo al centro.", response.getRespuesta());
    }
}
