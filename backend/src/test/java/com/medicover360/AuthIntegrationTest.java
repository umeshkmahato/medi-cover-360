package com.medicover360;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import com.medicover360.dto.AuthDtos;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Container
    static final GenericContainer<?> postgres = new GenericContainer<>(DockerImageName.parse("postgres:15-alpine"))
            .withEnv(Map.of(
                    "POSTGRES_DB", "testdb",
                    "POSTGRES_USER", "test",
                    "POSTGRES_PASSWORD", "test"
            ))
            .withExposedPorts(5432);

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String host = postgres.getHost();
        Integer port = postgres.getFirstMappedPort();
        registry.add("spring.datasource.url", () -> "jdbc:postgresql://" + host + ":" + port + "/testdb");
        registry.add("spring.datasource.username", () -> "test");
        registry.add("spring.datasource.password", () -> "test");
    }

    @Test
    void shouldRegisterAndLoginCompanyAdmin() throws Exception {
        AuthDtos.RegisterCompanyAdminRequest registerRequest = new AuthDtos.RegisterCompanyAdminRequest();
        registerRequest.setCompanyName("Container Corp");
        registerRequest.setRegistrationNumber("CONT-001");
        registerRequest.setCompanyEmail("info@container.com");
        registerRequest.setCompanyPhone("1231231234");
        registerRequest.setCompanyAddress("123 Container Drive");
        registerRequest.setFirstName("Container");
        registerRequest.setLastName("Admin");
        registerRequest.setEmail("admin@container.com");
        registerRequest.setPassword("StrongPass1!");
        registerRequest.setPhone("9876543210");

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(JsonUtils.toJson(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());

        AuthDtos.LoginRequest loginRequest = new AuthDtos.LoginRequest();
        loginRequest.setEmail("admin@container.com");
        loginRequest.setPassword("StrongPass1!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(JsonUtils.toJson(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }
}
