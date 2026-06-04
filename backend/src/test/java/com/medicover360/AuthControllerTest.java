package com.medicover360;

import com.medicover360.dto.AuthDtos;
import com.medicover360.security.JwtAuthFilter;
import com.medicover360.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = com.medicover360.web.AuthController.class,
        excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

        @MockBean
        private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldRegisterCompanyAdmin() throws Exception {
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setAccessToken("access-token");
        response.setRefreshToken("refresh-token");
        response.setRole("COMPANY_ADMIN");
        response.setUserId(UUID.randomUUID());
        response.setCompanyId(UUID.randomUUID());

        AuthDtos.RegisterCompanyAdminRequest request = new AuthDtos.RegisterCompanyAdminRequest();
        request.setCompanyName("Acme Corp");
        request.setRegistrationNumber("REG-123");
        request.setCompanyEmail("company@acme.com");
        request.setCompanyPhone("1234567890");
        request.setCompanyAddress("1 Acme Way");
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setEmail("jane.doe@acme.com");
        request.setPassword("Secret123!");
        request.setPhone("9876543210");

        when(authService.registerCompanyAdmin(any(AuthDtos.RegisterCompanyAdminRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.role").value("COMPANY_ADMIN"));
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setAccessToken("login-access");
        response.setRefreshToken("login-refresh");
        response.setRole("COMPANY_ADMIN");
        response.setUserId(UUID.randomUUID());

        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setEmail("jane.doe@acme.com");
        request.setPassword("Secret123!");

        when(authService.login(any(AuthDtos.LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("login-access"));
    }

    @Test
    void shouldRefreshToken() throws Exception {
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setAccessToken("new-access");
        response.setRefreshToken("new-refresh");
        response.setRole("COMPANY_ADMIN");
        response.setUserId(UUID.randomUUID());

        AuthDtos.TokenRefreshRequest request = new AuthDtos.TokenRefreshRequest();
        request.setRefreshToken("existing-refresh");

        when(authService.refresh(any(AuthDtos.TokenRefreshRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access"));
    }

    @Test
    void shouldLogout() throws Exception {
        doNothing().when(authService).logout(any(String.class));

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer dummy-token"))
                .andExpect(status().isNoContent());
    }
}
