package com.medicover360.repository;

import com.medicover360.domain.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApprovalRepository extends JpaRepository<Approval, UUID> {
}

