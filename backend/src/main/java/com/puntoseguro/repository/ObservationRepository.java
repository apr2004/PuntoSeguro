package com.puntoseguro.repository;
import com.puntoseguro.entity.Observation; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.LocalDateTime; import java.util.Collection; import java.util.List;
public interface ObservationRepository extends JpaRepository<Observation, Integer> {
 List<Observation> findTop5ByStudentIdAndFechaCreacionGreaterThanEqualAndFechaCreacionLessThanOrderByFechaCreacionDescIdDesc(
     Integer studentId, java.time.LocalDateTime start, java.time.LocalDateTime end);
 @Query("SELECT o FROM Observation o WHERE o.id = :id AND o.student.id = :studentId")
 java.util.Optional<Observation> findByIdAndStudentId(@Param("id") Integer id,@Param("studentId") Integer studentId);
 @Query("SELECT o FROM Observation o JOIN FETCH o.author WHERE o.student.id = :studentId ORDER BY o.fechaCreacion DESC, o.id DESC")
 List<Observation> findByStudentNewestFirst(@Param("studentId") Integer studentId);

 @Query("""
         SELECT o.student.id AS studentId, count(o.id) AS total
         FROM Observation o
         WHERE o.student.id IN :studentIds AND o.indicioAbandono
               AND o.fechaCreacion >= :from AND o.fechaCreacion < :until
         GROUP BY o.student.id
         """)
 List<StudentSignalCount> countDropoutIndicators(Collection<Integer> studentIds, LocalDateTime from, LocalDateTime until);
}
