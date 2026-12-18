package com.puntoseguro.service;

import com.puntoseguro.dto.CaseFollowUp.*;
import com.puntoseguro.entity.CaseMeasure;
import com.puntoseguro.entity.CaseMeasure.Kind;
import com.puntoseguro.entity.CaseMeasure.Outcome;
import com.puntoseguro.entity.CaseMeasure.Status;
import com.puntoseguro.entity.CaseMeasureHistory;
import com.puntoseguro.entity.ConfirmedCase;
import com.puntoseguro.entity.RecommendationDecision;
import com.puntoseguro.entity.RecommendationDecision.Decision;
import com.puntoseguro.entity.UserEntity;
import com.puntoseguro.mapper.CaseFollowUpMapper;
import com.puntoseguro.repository.CaseMeasureHistoryRepository;
import com.puntoseguro.repository.CaseMeasureRepository;
import com.puntoseguro.repository.ConfirmedCaseRepository;
import com.puntoseguro.repository.RecommendationDecisionRepository;
import com.puntoseguro.repository.StudentRepository;
import com.puntoseguro.security.PuntoSeguroPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CaseFollowUpService {
    private static final int MIN_OUTCOME_GROUP = 3;
    private static final List<String> GENERAL_GUIDANCE = List.of(
            "Revisar el contexto con orientación y aplicar el protocolo del centro.",
            "Acordar con el equipo responsable una medida de apoyo y una fecha de seguimiento."
    );

    private final StudentAccessService access;
    private final StudentRepository students;
    private final ConfirmedCaseRepository cases;
    private final CaseMeasureRepository measures;
    private final CaseMeasureHistoryRepository history;
    private final RecommendationDecisionRepository decisions;
    private final CaseFollowUpMapper mapper;

    @Transactional(readOnly = true)
    public List<CaseResponse> listCases(Integer studentId, PuntoSeguroPrincipal principal) {
        access.write(principal, studentId);
        if (!students.existsById(studentId)) throw missing("Estudiante no encontrado.");
        return cases.findByStudentIdOrderByIdDesc(studentId).stream().map(mapper::toCase).toList();
    }

    public CaseResponse confirm(Integer studentId, CaseRequest request, PuntoSeguroPrincipal principal) {
        access.centre(principal);
        var student = students.findById(studentId).orElseThrow(() -> missing("Estudiante no encontrado."));

        var item = new ConfirmedCase();
        item.setStudent(student);
        item.setAuthor(access.current(principal));
        item.setType(request.getTipo());
        item.setRecurrence(request.getReiteracion());
        item.setBasis(request.getFundamento().strip());
        item.setReusable(request.isReutilizable());
        item.setCreatedAt(Instant.now().truncatedTo(ChronoUnit.MICROS));
        return mapper.toCase(cases.save(item));
    }

    @Transactional(readOnly = true)
    public List<MeasureResponse> listMeasures(Integer studentId, Integer caseId, PuntoSeguroPrincipal principal) {
        requireCase(studentId, caseId, principal);
        return measures.findByConfirmedCaseIdOrderByIdDesc(caseId).stream().map(mapper::toMeasure).toList();
    }

    public MeasureResponse createMeasure(Integer studentId, Integer caseId, MeasureRequest request,
                                         PuntoSeguroPrincipal principal) {
        var item = new CaseMeasure();
        item.setConfirmedCase(requireCase(studentId, caseId, principal));
        var author = access.current(principal);
        var now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        item.setAuthor(author);
        item.setCreatedAt(now);
        apply(item, request, author, now);
        measures.saveAndFlush(item);
        history.save(new CaseMeasureHistory(item, author, now));
        return mapper.toMeasure(item);
    }

    public MeasureResponse updateMeasure(Integer studentId, Integer caseId, Integer measureId,
                                         MeasureUpdate request, PuntoSeguroPrincipal principal) {
        var item = requireMeasure(studentId, caseId, measureId, principal);
        if (!item.getVersion().equals(request.getVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Otra persona cambió la medida. Vuelve a cargarla.");
        }
        if (item.getKind() == request.getTipo() && item.getStatus() == request.getEstado()
                && item.getOutcome() == request.getResultado()
                && item.getDescription().equals(request.getDescripcion().strip())) {
            return mapper.toMeasure(item);
        }

        var now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var editor = access.current(principal);
        apply(item, request, editor, now);
        measures.saveAndFlush(item);
        history.save(new CaseMeasureHistory(item, editor, now));
        return mapper.toMeasure(item);
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(Integer studentId, Integer caseId, Integer measureId,
                                         PuntoSeguroPrincipal principal) {
        requireMeasure(studentId, caseId, measureId, principal);
        return history.findByMeasureIdOrderByVersionAsc(measureId).stream().map(mapper::toHistory).toList();
    }

    @Transactional(readOnly = true)
    public Recommendations recommendations(Integer studentId, Integer caseId, PuntoSeguroPrincipal principal) {
        var item = requireCase(studentId, caseId, principal);
        var precedents = measures.findPrecedents(item.getType().name(), item.getRecurrence().name(), studentId, caseId)
                .stream().map(this::precedent).toList();
        return new Recommendations(precedents, precedents.isEmpty() ? GENERAL_GUIDANCE : List.of());
    }

    @Transactional(readOnly = true)
    public List<DecisionResponse> listDecisions(Integer studentId, Integer caseId, PuntoSeguroPrincipal principal) {
        requireCase(studentId, caseId, principal);
        return decisions.findByConfirmedCaseIdOrderByIdDesc(caseId).stream().map(mapper::toDecision).toList();
    }

    /**
     * Registra si se aplica o se descarta una Medida recomendada. Una Medida aplicada queda registrada
     * en el caso; cuando tenga resultado, el caso (si es reutilizable) la aporta como Precedente.
     */
    public DecisionResponse decide(Integer studentId, Integer caseId, DecisionRequest request,
                                   PuntoSeguroPrincipal principal) {
        var item = requireCase(studentId, caseId, principal);
        boolean recommended = recommendations(studentId, caseId, principal).getPrecedentes().stream()
                .anyMatch(precedent -> precedent.getMedidaAplicada() == request.getMedida());
        if (!recommended) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esa medida no figura entre las recomendadas para este caso.");
        }
        if (decisions.existsByConfirmedCaseIdAndKind(caseId, request.getMedida())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya se registró una decisión sobre esa medida.");
        }

        var decision = new RecommendationDecision();
        decision.setConfirmedCase(item);
        decision.setKind(request.getMedida());
        decision.setDecision(request.getDecision());
        decision.setObservation(request.getObservacion().strip());
        decision.setAuthor(access.current(principal));
        decision.setDecidedAt(Instant.now().truncatedTo(ChronoUnit.MICROS));
        if (request.getDecision() == Decision.APLICADA) {
            var measure = new MeasureRequest();
            measure.setTipo(request.getMedida());
            measure.setDescripcion(request.getObservacion());
            measure.setEstado(Status.EN_SEGUIMIENTO);
            measure.setResultado(Outcome.DESCONOCIDO);
            var created = createMeasure(studentId, caseId, measure, principal);
            decision.setMeasure(measures.getReferenceById(created.getId()));
        }
        return mapper.toDecision(decisions.save(decision));
    }

    private Precedent precedent(CaseMeasureRepository.PrecedentGroup group) {
        var results = new ArrayList<Outcome>();
        if (group.getFavorables() >= MIN_OUTCOME_GROUP) results.add(Outcome.FAVORABLE);
        if (group.getSinMejora() >= MIN_OUTCOME_GROUP) results.add(Outcome.SIN_MEJORA);
        if (group.getDesconocidos() >= MIN_OUTCOME_GROUP) results.add(Outcome.DESCONOCIDO);
        var factors = group.getCoincide() ? List.of("TIPO_ACOSO", "REITERACION") : List.of("TIPO_ACOSO");
        return new Precedent(Kind.valueOf(group.getTipo()), factors, results);
    }

    private ConfirmedCase requireCase(Integer studentId, Integer caseId, PuntoSeguroPrincipal principal) {
        access.write(principal, studentId);
        return cases.findByIdAndStudentId(caseId, studentId).orElseThrow(() -> missing("Caso confirmado no encontrado."));
    }

    private CaseMeasure requireMeasure(Integer studentId, Integer caseId, Integer measureId,
                                       PuntoSeguroPrincipal principal) {
        requireCase(studentId, caseId, principal);
        return measures.findByIdAndConfirmedCaseId(measureId, caseId)
                .orElseThrow(() -> missing("Medida no encontrada."));
    }

    private void apply(CaseMeasure item, MeasureRequest request, UserEntity actor, Instant now) {
        if (request.getEstado() == Status.PENDIENTE && request.getResultado() != Outcome.DESCONOCIDO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Una medida pendiente aún no tiene resultado.");
        }
        item.setKind(request.getTipo());
        item.setDescription(request.getDescripcion().strip());
        item.setStatus(request.getEstado());
        item.setOutcome(request.getResultado());
        if (item.getStatus() == Status.PENDIENTE) {
            item.setAppliedAt(null);
            item.setAppliedBy(null);
        } else if (item.getAppliedAt() == null) {
            item.setAppliedAt(now);
            item.setAppliedBy(actor);
        }
    }

    private ResponseStatusException missing(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
