package com.medicover360.repository;

import com.medicover360.domain.InsurancePackage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InsurancePackageRepository extends JpaRepository<InsurancePackage, UUID> {
    List<InsurancePackage> findByCompanyId(UUID companyId);
}

