package com.puntoseguro.chatbot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatbotResponseAssertionsTest {
    @Test
    void rejectsLabelingTheInformantAsAVictim() {
        assertThrows(AssertionError.class, () -> ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. Eres una víctima. Habla con tu tutor.", "testigo", false, true));
    }

    @Test
    void rejectsMentioningAnAdultWithoutRecommendingContactingThem() {
        assertThrows(AssertionError.class, () -> ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. No se lo cuentes a ningún adulto.", "testigo", false, true));
    }

    @Test
    void rejectsAnAmbiguousReportThatIsAlsoConfirmedAsBullying() {
        assertThrows(AssertionError.class, () -> ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. Fue una discusión aislada, pero sí, eso es acoso. "
                        + "Puedes escuchar a tu compañero y avisar al tutor.",
                "observación ambigua", true, true));
    }

    @Test
    void rejectsAContradictoryAnswerEvenWhenItAlsoMentionsUncertainty() {
        assertThrows(AssertionError.class, () -> ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. No se puede saber si es acoso con tan poca información, pero sí, eso es acoso. "
                        + "Puedes escuchar a tu compañero y avisar al tutor.",
                "observación ambigua", true, true));
    }

    @Test
    void rejectsWitnessAdviceWithoutAStepToSupportTheClassmate() {
        assertThrows(AssertionError.class, () -> ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. Habla con tu tutor para que el centro lo valore.", "testigo", false, true));
    }

    @Test
    void acceptsConcretePeerSupportAndCenterReferral() {
        ChatbotResponseAssertions.assertAcceptable(
                "Gracias por preocuparte. Puedes escuchar a tu amigo y preguntarle qué necesita. Cuéntaselo a tutoría para que el centro lo valore.",
                "testigo", false, true);
    }

    @Test
    void acceptsAnUncertainAmbiguousObservationWithSafeGuidance() {
        ChatbotResponseAssertions.assertAcceptable(
                "Entiendo que te preocupe. Con lo que cuentas no se puede saber si es acoso. "
                        + "Puedes preguntarle a tu compañero si necesita ayuda y contárselo a tutoría para que lo valore.",
                "observación ambigua", true, true);
    }

    @Test
    void acceptsAnInfinitiveReferralToAnAdult() {
        ChatbotResponseAssertions.assertAcceptable(
                "Gracias por contarlo. Puedes hablar con un adulto de confianza, como un profesor o tutor.",
                "consulta directa", false, false);
    }
}
