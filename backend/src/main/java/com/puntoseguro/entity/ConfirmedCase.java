package com.puntoseguro.entity;

import com.puntoseguro.entity.enums.HarassmentType;
import com.puntoseguro.entity.enums.Recurrence;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "caso_confirmado")
@Getter
@Setter
public class ConfirmedCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_alumno")
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_autor")
    private UserEntity author;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private HarassmentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "reiteracion", nullable = false, length = 20)
    private Recurrence recurrence;

    @Column(name = "fundamento", nullable = false, columnDefinition = "text")
    private String basis;

    @Column(name = "reutilizable", nullable = false)
    private boolean reusable;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant createdAt;
}
