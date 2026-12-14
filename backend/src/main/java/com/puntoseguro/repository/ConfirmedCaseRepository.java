package com.puntoseguro.repository;

import com.puntoseguro.entity.ConfirmedCase;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfirmedCaseRepository extends JpaRepository<ConfirmedCase, Integer> {
    @EntityGraph(attributePaths = "author")
    List<ConfirmedCase> findByStudentIdOrderByIdDesc(Integer studentId);
    Optional<ConfirmedCase> findByIdAndStudentId(Integer id, Integer studentId);
}
