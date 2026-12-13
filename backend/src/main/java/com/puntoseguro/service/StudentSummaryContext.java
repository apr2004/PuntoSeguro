package com.puntoseguro.service;

import com.puntoseguro.entity.Grade;
import com.puntoseguro.repository.AttendanceRepository;
import com.puntoseguro.repository.GradeRepository;
import com.puntoseguro.repository.ObservationRepository;
import com.puntoseguro.repository.StudentRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class StudentSummaryContext {
    private final StudentRepository students;
    private final GradeRepository grades;
    private final AttendanceRepository attendance;
    private final ObservationRepository observations;

    @Transactional(readOnly = true)
    public Map<String, Object> load(Integer sid, LocalDate today) {
        if (!students.existsById(sid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudiante no encontrado");
        }

        LocalDate recentStart = today.minusDays(13);
        LocalDate previousStart = recentStart.minusDays(14);
        var facts = new LinkedHashMap<String, Object>();

        var counts = attendance.findByStudentIdAndDiaBetween(sid, recentStart, today).stream()
                .collect(Collectors.groupingBy(record -> record.getType().getNombre(), TreeMap::new, Collectors.counting()));
        counts.forEach((type, count) -> facts.put(nextReference(facts), Map.of("tipoAsistencia", type, "registros", count)));

        var gradesBySubject = grades.findByStudentIdAndFechaBetween(sid, previousStart, today).stream()
                .collect(Collectors.groupingBy(grade -> grade.getSubject().getNombre(), TreeMap::new, Collectors.toList()));
        gradesBySubject.forEach((subject, records) -> addGradeComparison(facts, subject, records, recentStart));

        observations.findTop5ByStudentIdAndFechaCreacionGreaterThanEqualAndFechaCreacionLessThanOrderByFechaCreacionDescIdDesc(
                sid, previousStart.atStartOfDay(), today.plusDays(1).atStartOfDay())
                .forEach(observation -> facts.put(nextReference(facts), Map.of("observacionFicticia", observation.getTexto())));
        return facts;
    }

    private static void addGradeComparison(Map<String, Object> facts, String subject, List<Grade> records, LocalDate recentStart) {
        var periods = records.stream().collect(Collectors.partitioningBy(grade -> !grade.getFecha().isBefore(recentStart)));
        var recent = periods.get(true);
        var previous = periods.get(false);
        var comparison = new LinkedHashMap<String, Object>();
        comparison.put("asignatura", subject);
        if (recent.isEmpty() || previous.isEmpty()) {
            comparison.put("limitacion", recent.isEmpty()
                    ? "Faltan calificaciones del periodo reciente para comparar."
                    : "Faltan calificaciones del periodo anterior para comparar.");
        } else {
            comparison.put("cantidadCalificacionesRecientes", recent.size());
            comparison.put("cantidadCalificacionesAnteriores", previous.size());
            comparison.put("mediaReciente", average(recent));
            comparison.put("mediaAnterior", average(previous));
        }
        facts.put(nextReference(facts), comparison);
    }

    private static BigDecimal average(List<Grade> grades) {
        return grades.stream().map(Grade::getNota).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
    }

    private static String nextReference(Map<String, Object> facts) {
        return "D" + (facts.size() + 1);
    }
}