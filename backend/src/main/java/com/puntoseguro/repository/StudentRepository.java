package com.puntoseguro.repository;
import com.puntoseguro.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;
public interface StudentRepository extends JpaRepository<Student, Integer> {
    @Query("SELECT a.student FROM TeacherAssignment a WHERE a.teacher.id = :teacherId")
    List<Student> findAssignedToTeacher(UUID teacherId);
}
