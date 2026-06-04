package com.medicover360;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.security.JwtService;
import com.medicover360.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = com.medicover360.web.ClaimController.class,
        excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClaimService claimService;

        @MockBean
        private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockBean
    private JwtService jwtService;

        @MockBean
        private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldCreateClaim() throws Exception {
        UUID doctorUserId = UUID.randomUUID();
        AuthDtos.CreateClaimRequest request = new AuthDtos.CreateClaimRequest();
        request.setInsuranceId("INS-999");
        request.setHospitalName("City Hospital");
        request.setTreatmentDescription("Routine checkup");
        request.setExpenseAmount(BigDecimal.valueOf(1200));
        request.setExpenseDate(LocalDate.now());
        request.setNotes("No issues");

        ViewDtos.ClaimView view = ViewDtos.ClaimView.builder()
                .id(UUID.randomUUID())
                .insuranceId("INS-999")
                .hospitalName("City Hospital")
                .amount(BigDecimal.valueOf(1200))
                .status(null)
                .build();

        when(jwtService.extractUserId(eq("access-token"))).thenReturn(doctorUserId);
        when(claimService.create(eq(doctorUserId), any(AuthDtos.CreateClaimRequest.class))).thenReturn(view);

        mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer access-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insuranceId").value("INS-999"));
    }

    @Test
    void shouldListClaimsForCompany() throws Exception {
        UUID companyId = UUID.randomUUID();
        ViewDtos.ClaimView view = ViewDtos.ClaimView.builder()
                .id(UUID.randomUUID())
                .insuranceId("INS-100")
                .hospitalName("Clinic A")
                .build();

        when(claimService.listForCompany(companyId)).thenReturn(List.of(view));

        mockMvc.perform(get("/api/claims").header("X-Tenant-Id", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].insuranceId").value("INS-100"));
    }

    @Test
    void shouldApproveClaim() throws Exception {
        UUID claimId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();
        AuthDtos.ClaimDecisionRequest request = new AuthDtos.ClaimDecisionRequest();
        request.setRemarks("Approved");

        ViewDtos.ClaimView view = ViewDtos.ClaimView.builder()
                .id(claimId)
                .status(null)
                .remarks("Approved")
                .build();

        when(claimService.approve(eq(claimId), eq(approverId), eq("Approved"))).thenReturn(view);

        mockMvc.perform(put("/api/claims/{id}/approve", claimId)
                        .header("X-User-Id", approverId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remarks").value("Approved"));
    }

    @Test
    void shouldRejectClaim() throws Exception {
        UUID claimId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();
        AuthDtos.ClaimDecisionRequest request = new AuthDtos.ClaimDecisionRequest();
        request.setRemarks("Rejected");

        ViewDtos.ClaimView view = ViewDtos.ClaimView.builder()
                .id(claimId)
                .status(null)
                .remarks("Rejected")
                .build();

        when(claimService.reject(eq(claimId), eq(approverId), eq("Rejected"))).thenReturn(view);

        mockMvc.perform(put("/api/claims/{id}/reject", claimId)
                        .header("X-User-Id", approverId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remarks").value("Rejected"));
    }
}
