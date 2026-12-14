package com.puntoseguro.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DropoutAlertResponse {
    private Integer alumnoId;
    private String nombre;
    private String apellidos;
    private int diasAnalizados;
    private List<Factor> factores;

    public enum Signal { FALTAS_INJUSTIFICADAS, MEDIA_BAJA, OBSERVACIONES_MARCADAS }

    @Getter
    @AllArgsConstructor
    public static class Factor {
        private Signal tipo;
        private double valor;
    }
}
