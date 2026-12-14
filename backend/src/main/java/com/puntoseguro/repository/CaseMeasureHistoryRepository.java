package com.puntoseguro.repository;

import com.puntoseguro.entity.CaseMeasureHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseMeasureHistoryRepository extends JpaRepository<CaseMeasureHistory, Integer> {
    @EntityGraph(attributePaths = {"editor", "appliedBy"})
    List<CaseMeasureHistory> findByMeasureIdOrderByVersionAsc(Integer measureId);
}
