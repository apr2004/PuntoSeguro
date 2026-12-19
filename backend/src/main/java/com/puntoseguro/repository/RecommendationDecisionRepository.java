package com.puntoseguro.repository;

import com.puntoseguro.entity.CaseMeasure;
import com.puntoseguro.entity.RecommendationDecision;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationDecisionRepository extends JpaRepository<RecommendationDecision, Integer> {
    @EntityGraph(attributePaths = {"author", "measure"})
    List<RecommendationDecision> findByConfirmedCaseIdOrderByIdDesc(Integer caseId);
    boolean existsByConfirmedCaseIdAndKind(Integer caseId, CaseMeasure.Kind kind);
}
