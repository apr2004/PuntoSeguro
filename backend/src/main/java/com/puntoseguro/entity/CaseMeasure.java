package com.puntoseguro.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "medida_seguimiento")
@Getter
@Setter
public class CaseMeasure {
    public enum Kind { ENTREVISTA, SEGUIMIENTO, SUPERVISION, APOYO_ORIENTACION, CONTACTO_FAMILIA, OTRA }
    public enum Status { PENDIENTE, EN_SEGUIMIENTO, FINALIZADA }
    public enum Outcome { DESCONOCIDO, FAVORABLE, SIN_MEJORA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caso")
    private ConfirmedCase confirmedCase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_autor")
    private UserEntity author;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 24)
    private Kind kind;

    @Column(name = "descripcion", nullable = false, columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false, length = 20)
    private Outcome outcome;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aplicador")
    private UserEntity appliedBy;

    @Column(name = "fecha_aplicacion")
    private Instant appliedAt;

    @Version
    private Long version;
}
