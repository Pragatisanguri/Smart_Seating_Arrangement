package com.exam.seating.repository;

import com.exam.seating.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for Student entity.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, String> {
}
