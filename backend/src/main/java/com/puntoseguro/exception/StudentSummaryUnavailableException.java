package com.puntoseguro.exception;

public class StudentSummaryUnavailableException extends RuntimeException {
    public StudentSummaryUnavailableException() {
        super("La síntesis de IA no está disponible.");
    }
}