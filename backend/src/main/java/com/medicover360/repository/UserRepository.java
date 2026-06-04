package com.medicover360.repository;

import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    @Query("select u from User u where u.company.id = :companyId and u.role.name = :roleName")
    List<User> findByCompanyAndRole(UUID companyId, RoleName roleName);
}

