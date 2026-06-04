package com.medicover360;

import com.medicover360.dto.ViewDtos;
import com.medicover360.service.HealthCardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = com.medicover360.web.HealthCardController.class,
    excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
    }
)
@AutoConfigureMockMvc(addFilters = false)
class HealthCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthCardService healthCardService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

        @MockBean
        private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldGetHealthCardByEmployeeId() throws Exception {
        UUID employeeId = UUID.randomUUID();
        ViewDtos.HealthCardView view = ViewDtos.HealthCardView.builder()
                .employeeId(employeeId)
                .insuranceId("INS-123")
                .s3Url("https://example.com/card.pdf")
                .shareUrl("https://example.com/shared.pdf")
                .build();

        when(healthCardService.getByEmployee(employeeId)).thenReturn(view);

        mockMvc.perform(get("/api/health-cards/{employeeId}", employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insuranceId").value("INS-123"));
    }

    @Test
    void shouldGenerateHealthCard() throws Exception {
        UUID employeeId = UUID.randomUUID();
        ViewDtos.HealthCardView view = ViewDtos.HealthCardView.builder()
                .employeeId(employeeId)
                .insuranceId("INS-123")
                .s3Url("https://example.com/card.pdf")
                .shareUrl("https://example.com/shared.pdf")
                .build();

        when(healthCardService.generate(eq(employeeId))).thenReturn(view);

        mockMvc.perform(post("/api/health-cards/generate")
                        .param("employeeId", employeeId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shareUrl").value("https://example.com/shared.pdf"));
    }
}
