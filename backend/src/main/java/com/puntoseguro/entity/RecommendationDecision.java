package com.puntoseguro.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Decisión del personal autorizado sobre una Medida recomendada a partir de Precedentes (HU12). */
@Entity
@Table(name = "decision_recomendacion")
@Getter
@Setter
public class RecommendationDecision {
    public enum Decision { APLICADA, DESCARTADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caso")
    private ConfirmedCase confirmedCase;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_medida", nullable = false, length = 24)
    private CaseMeasure.Kind kind;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 20)
    private Decision decision;

    @Column(name = "observacion", nullable = false, columnDefinition = "text")
    private String observation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_medida")
    private CaseMeasure measure;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_autor")
    private UserEntity author;

    @Column(name = "fecha_decision", nullable = false)
    private Instant decidedAt;
}
