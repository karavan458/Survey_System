package com.survey.surveysystem.domain.repository.department;

import com.survey.surveysystem.domain.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findFirstByName(String name);
}
