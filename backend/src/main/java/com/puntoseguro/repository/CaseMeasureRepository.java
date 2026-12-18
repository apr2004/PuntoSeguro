package com.puntoseguro.repository;

import com.puntoseguro.entity.CaseMeasure;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CaseMeasureRepository extends JpaRepository<CaseMeasure, Integer> {
    @EntityGraph(attributePaths = {"author", "appliedBy"})
    List<CaseMeasure> findByConfirmedCaseIdOrderByIdDesc(Integer caseId);
    Optional<CaseMeasure> findByIdAndConfirmedCaseId(Integer id, Integer caseId);

    interface PrecedentGroup {
        String getTipo();
        boolean getCoincide();
        long getFavorables();
        long getSinMejora();
        long getDesconocidos();
    }

    // Solo se proyectan categorías y resultados agregados. Cada grupo exige tres alumnos distintos.
    // Primero las Medidas que coinciden en más factores y las que más resultados favorables tuvieron.
    @Query(value = """
            SELECT m.tipo,
                   (:reiteracion <> 'DESCONOCIDO' AND c.reiteracion = :reiteracion) AS coincide,
                   count(DISTINCT c.id_alumno) AS total,
                   count(DISTINCT CASE WHEN m.resultado = 'FAVORABLE' THEN c.id_alumno END) AS favorables,
                   count(DISTINCT CASE WHEN m.resultado = 'SIN_MEJORA' THEN c.id_alumno END) AS "sinMejora",
                   count(DISTINCT CASE WHEN m.resultado = 'DESCONOCIDO' THEN c.id_alumno END) AS desconocidos
            FROM medida_seguimiento m
            JOIN caso_confirmado c ON c.id = m.id_caso
            WHERE c.reutilizable AND c.tipo = :tipo AND c.id_alumno <> :studentId
                  AND c.id < :caseId AND m.fecha_aplicacion IS NOT NULL AND m.estado <> 'PENDIENTE'
            GROUP BY m.tipo, coincide
            HAVING count(DISTINCT c.id_alumno) >= 3
            ORDER BY coincide DESC, favorables DESC, total DESC, m.tipo
            LIMIT 6
            """, nativeQuery = true)
    List<PrecedentGroup> findPrecedents(String tipo, String reiteracion, Integer studentId, Integer caseId);
}
