package com.puntoseguro.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "medida_historial")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CaseMeasureHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medida")
    private CaseMeasure measure;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_editor")
    private UserEntity editor;

    @Column(nullable = false)
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 24)
    private CaseMeasure.Kind kind;

    @Column(name = "descripcion", nullable = false, columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private CaseMeasure.Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false, length = 20)
    private CaseMeasure.Outcome outcome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aplicador")
    private UserEntity appliedBy;

    @Column(name = "fecha_aplicacion")
    private Instant appliedAt;

    @Column(name = "fecha_edicion", nullable = false)
    private Instant editedAt;

    public CaseMeasureHistory(CaseMeasure measure, UserEntity editor, Instant editedAt) {
        this.measure = measure;
        this.editor = editor;
        this.editedAt = editedAt;
        this.version = measure.getVersion();
        this.kind = measure.getKind();
        this.description = measure.getDescription();
        this.status = measure.getStatus();
        this.outcome = measure.getOutcome();
        this.appliedAt = measure.getAppliedAt();
        this.appliedBy = measure.getAppliedBy();
    }
}
