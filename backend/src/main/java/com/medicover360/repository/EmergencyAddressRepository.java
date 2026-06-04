package com.medicover360.repository;

import com.medicover360.domain.EmergencyAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmergencyAddressRepository extends JpaRepository<EmergencyAddress, UUID> {
    Optional<EmergencyAddress> findByEmployeeId(UUID employeeId);
}

