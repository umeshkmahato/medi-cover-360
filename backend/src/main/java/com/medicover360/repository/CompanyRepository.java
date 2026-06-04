package com.medicover360.repository;

import com.medicover360.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findByRegistrationNumber(String registrationNumber);
    Optional<Company> findByEmail(String email);
}

