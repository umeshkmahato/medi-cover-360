package com.medicover360.repository;

import com.medicover360.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    Optional<Employee> findByInsuranceId(String insuranceId);
    List<Employee> findByCompanyId(UUID companyId);
}

