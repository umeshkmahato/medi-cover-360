package com.medicover360.security;

import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    @Test
    void shouldGenerateAndParseToken() {
        JwtService jwtService = new JwtService("test-secret-test-secret-test-secret-test-secret", 15, 1);
        Role role = new Role();
        role.setName(RoleName.COMPANY_ADMIN);
        User user = new User();
        user.setEmail("admin@company.com");
        user.setRole(role);
        user.setId(java.util.UUID.randomUUID());

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractEmail(token)).isEqualTo("admin@company.com");
    }
}

