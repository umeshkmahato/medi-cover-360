package com.medicover360.repository;

import com.medicover360.domain.ExpenseClaim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, UUID> {
    List<ExpenseClaim> findByCompanyId(UUID companyId);
    List<ExpenseClaim> findByEmployeeId(UUID employeeId);
    List<ExpenseClaim> findByDoctorId(UUID doctorId);
}

