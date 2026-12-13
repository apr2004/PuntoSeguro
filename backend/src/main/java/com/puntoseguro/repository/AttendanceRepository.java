package com.puntoseguro.repository;

import com.puntoseguro.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    List<Attendance> findByStudentIdOrderByIdDesc(Integer studentId);
    List<Attendance> findByStudentIdAndDiaBetween(Integer studentId, LocalDate start, LocalDate end);
    Optional<Attendance> findByIdAndStudentId(Integer id, Integer studentId);

    @Query("""
            SELECT a.student.id AS studentId, count(DISTINCT a.dia) AS total
            FROM Attendance a
            WHERE a.student.id IN :studentIds AND a.dia BETWEEN :from AND :to
                  AND lower(trim(a.type.nombre)) IN ('falta', 'falta injustificada')
            GROUP BY a.student.id
            """)
    List<StudentSignalCount> countAbsentDays(Collection<Integer> studentIds, LocalDate from, LocalDate to);
}
