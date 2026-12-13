package com.puntoseguro.dto;

import com.puntoseguro.entity.CaseMeasure.Kind;
import com.puntoseguro.entity.CaseMeasure.Outcome;
import com.puntoseguro.entity.CaseMeasure.Status;
import com.puntoseguro.entity.enums.HarassmentType;
import com.puntoseguro.entity.enums.Recurrence;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

public final class CaseFollowUp {
    private CaseFollowUp() {}

    @Getter
    @Setter
    public static class CaseRequest {
        @NotNull private HarassmentType tipo;
        @NotNull private Recurrence reiteracion;
        @NotBlank @Size(max = 2000) private String fundamento;
        private boolean reutilizable;
    }

    @Getter
    @AllArgsConstructor
    public static class CaseResponse {
        private Integer id;
        private HarassmentType tipo;
        private Recurrence reiteracion;
        private String fundamento;
        private boolean reutilizable;
        private AuthorResponse autor;
        private Instant fechaCreacion;
    }

    @Getter
    @Setter
    public static class MeasureRequest {
        @NotNull private Kind tipo;
        @NotBlank @Size(max = 2000) private String descripcion;
        @NotNull private Status estado;
        @NotNull private Outcome resultado;
    }

    @Getter
    @Setter
    public static class MeasureUpdate extends MeasureRequest {
        @NotNull @PositiveOrZero private Long version;
    }

    @Getter
    @AllArgsConstructor
    public static class MeasureResponse {
        private Integer id;
        private Long version;
        private Kind tipo;
        private String descripcion;
        private Status estado;
        private Outcome resultado;
        private AuthorResponse autor;
        private Instant fechaCreacion;
        private Instant fechaAplicacion;
        private AuthorResponse aplicadoPor;
    }

    @Getter
    @AllArgsConstructor
    public static class HistoryResponse {
        private Long version;
        private Kind tipo;
        private String descripcion;
        private Status estado;
        private Outcome resultado;
        private AuthorResponse editor;
        private Instant fechaEdicion;
        private Instant fechaAplicacion;
        private AuthorResponse aplicadoPor;
    }

    @Getter
    @AllArgsConstructor
    public static class Recommendations {
        private List<Precedent> precedentes;
        private List<String> pautasGenerales;
    }

    @Getter
    @AllArgsConstructor
    public static class Precedent {
        private Kind medidaAplicada;
        private List<String> coincidencias;
        private List<Outcome> resultadosObservados;
    }
}
