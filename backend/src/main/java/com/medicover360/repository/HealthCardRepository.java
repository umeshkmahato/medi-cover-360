package com.medicover360.repository;

import com.medicover360.domain.HealthCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface HealthCardRepository extends JpaRepository<HealthCard, UUID> {
    Optional<HealthCard> findByEmployeeId(UUID employeeId);
}

