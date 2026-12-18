package com.puntoseguro.mapper;

import com.puntoseguro.dto.AuthorResponse;
import com.puntoseguro.dto.CaseFollowUp.*;
import com.puntoseguro.entity.CaseMeasure;
import com.puntoseguro.entity.CaseMeasureHistory;
import com.puntoseguro.entity.ConfirmedCase;
import com.puntoseguro.entity.RecommendationDecision;
import com.puntoseguro.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class CaseFollowUpMapper {
    public CaseResponse toCase(ConfirmedCase item) {
        return new CaseResponse(item.getId(), item.getType(), item.getRecurrence(), item.getBasis(),
                item.isReusable(), author(item.getAuthor()), item.getCreatedAt());
    }

    public MeasureResponse toMeasure(CaseMeasure item) {
        return new MeasureResponse(item.getId(), item.getVersion(), item.getKind(), item.getDescription(),
                item.getStatus(), item.getOutcome(), author(item.getAuthor()), item.getCreatedAt(), item.getAppliedAt(), author(item.getAppliedBy()));
    }

    public HistoryResponse toHistory(CaseMeasureHistory item) {
        return new HistoryResponse(item.getVersion(), item.getKind(), item.getDescription(), item.getStatus(),
                item.getOutcome(), author(item.getEditor()), item.getEditedAt(), item.getAppliedAt(), author(item.getAppliedBy()));
    }

    public DecisionResponse toDecision(RecommendationDecision item) {
        return new DecisionResponse(item.getId(), item.getKind(), item.getDecision(), item.getObservation(),
                item.getMeasure() == null ? null : item.getMeasure().getId(), author(item.getAuthor()), item.getDecidedAt());
    }

    private AuthorResponse author(UserEntity user) {
        return user == null ? null : new AuthorResponse(user.getId(), user.getNombre());
    }
}
