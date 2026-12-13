package com.puntoseguro.repository;

import com.puntoseguro.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Integer> {
    List<Grade> findByStudentIdOrderByIdDesc(Integer studentId);
    List<Grade> findByStudentIdAndFechaBetween(Integer studentId, LocalDate start, LocalDate end);
    Optional<Grade> findByIdAndStudentId(Integer id, Integer studentId);

    interface GradeAverage extends StudentSignalCount {
        double getAverage();
    }

    @Query("""
            SELECT g.student.id AS studentId, count(g.id) AS total, avg(g.nota) AS average
            FROM Grade g
            WHERE g.student.id IN :studentIds AND g.fecha BETWEEN :from AND :to
            GROUP BY g.student.id
            """)
    List<GradeAverage> recentAverages(Collection<Integer> studentIds, LocalDate from, LocalDate to);
}
