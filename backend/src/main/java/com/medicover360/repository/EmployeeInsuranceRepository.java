package com.medicover360.repository;

import com.medicover360.domain.EmployeeInsurance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeInsuranceRepository extends JpaRepository<EmployeeInsurance, UUID> {
    Optional<EmployeeInsurance> findByEmployeeId(UUID employeeId);
}

