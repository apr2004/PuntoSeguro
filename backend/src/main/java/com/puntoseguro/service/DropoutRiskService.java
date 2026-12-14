package com.puntoseguro.service;

import com.puntoseguro.config.DropoutRiskProperties;
import com.puntoseguro.dto.DropoutAlertResponse;
import com.puntoseguro.dto.DropoutAlertResponse.Factor;
import com.puntoseguro.dto.DropoutAlertResponse.Signal;
import com.puntoseguro.entity.Student;
import com.puntoseguro.repository.*;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DropoutRiskService {
    private final StudentAccessService access;
    private final StudentRepository students;
    private final AttendanceRepository attendance;
    private final GradeRepository grades;
    private final ObservationRepository observations;
    private final DropoutRiskProperties rules;

    public List<DropoutAlertResponse> alerts(PuntoSeguroPrincipal principal) {
        var user = access.current(principal);
        List<Student> visible = switch (user.getRole()) {
            case CENTRO -> students.findAll();
            case PROFESOR -> students.findAssignedToTeacher(user.getId());
            default -> throw new AccessDeniedException("Sin permiso para consultar alertas de abandono.");
        };
        if (visible.isEmpty()) return List.of();

        var studentIds = visible.stream().map(Student::getId).toList();
        var today = LocalDate.now(ZoneOffset.UTC);
        var from = today.minusDays(rules.getWindowDays() - 1L);
        var absences = counts(attendance.countAbsentDays(studentIds, from, today));
        var averages = grades.recentAverages(studentIds, from, today).stream()
                .collect(Collectors.toMap(StudentSignalCount::getStudentId, Function.identity()));
        var notes = counts(observations.countDropoutIndicators(studentIds, from.atStartOfDay(),
                today.plusDays(1).atStartOfDay()));

        return visible.stream()
                .map(student -> alert(student, absences.getOrDefault(student.getId(), 0L),
                        averages.get(student.getId()), notes.getOrDefault(student.getId(), 0L)))
                .filter(item -> item.getFactores().size() >= rules.getMinimumSignals())
                .sorted(Comparator.comparingInt((DropoutAlertResponse item) -> item.getFactores().size()).reversed()
                        .thenComparing(DropoutAlertResponse::getApellidos)
                        .thenComparing(DropoutAlertResponse::getNombre)
                        .thenComparing(DropoutAlertResponse::getAlumnoId))
                .toList();
    }

    private DropoutAlertResponse alert(Student student, long absentDays, GradeRepository.GradeAverage grades,
                                       long markedNotes) {
        var factors = new ArrayList<Factor>(3);
        if (absentDays >= rules.getAbsentDays()) {
            factors.add(new Factor(Signal.FALTAS_INJUSTIFICADAS, absentDays));
        }
        if (grades != null && grades.getTotal() >= rules.getGradeSample()) {
            double average = Math.round(grades.getAverage() * 100) / 100.0;
            if (average < rules.getGradeThreshold()) factors.add(new Factor(Signal.MEDIA_BAJA, average));
        }
        if (markedNotes > 0) factors.add(new Factor(Signal.OBSERVACIONES_MARCADAS, markedNotes));
        return new DropoutAlertResponse(student.getId(), student.getNombre(), student.getApellidos(),
                rules.getWindowDays(), List.copyOf(factors));
    }

    private Map<Integer, Long> counts(List<StudentSignalCount> results) {
        return results.stream().collect(Collectors.toMap(StudentSignalCount::getStudentId, StudentSignalCount::getTotal));
    }
}
