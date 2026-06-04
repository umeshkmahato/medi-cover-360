package com.medicover360;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.service.EmployeeService;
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
        controllers = com.medicover360.web.EmployeeController.class,
        excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

        @MockBean
        private JpaMetamodelMappingContext jpaMetamodelMappingContext;

        @MockBean
        private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldCreateEmployee() throws Exception {
        UUID companyId = UUID.randomUUID();
        AuthDtos.AddEmployeeRequest request = new AuthDtos.AddEmployeeRequest();
        request.setEmployeeId("EMP-1001");
        request.setFirstName("John");
        request.setLastName("Smith");
        request.setEmail("john.smith@example.com");
        request.setMobile("1234567890");
        request.setDateOfJoining(LocalDate.of(2024, 1, 1));
        request.setPackageId(UUID.randomUUID());

        ViewDtos.EmployeeView view = ViewDtos.EmployeeView.builder()
                .id(UUID.randomUUID())
                .employeeId("EMP-1001")
                .insuranceId("INS-123")
                .fullName("John Smith")
                .email("john.smith@example.com")
                .packageName("Gold")
                .remainingCoverage(java.math.BigDecimal.valueOf(100000))
                .approved(false)
                .build();

        when(employeeService.addEmployee(eq(companyId), any(AuthDtos.AddEmployeeRequest.class))).thenReturn(view);

        mockMvc.perform(post("/api/employees")
                        .header("X-Tenant-Id", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value("EMP-1001"));
    }

    @Test
    void shouldListEmployees() throws Exception {
        UUID companyId = UUID.randomUUID();
        ViewDtos.EmployeeView view = ViewDtos.EmployeeView.builder()
                .id(UUID.randomUUID())
                .employeeId("EMP-1001")
                .fullName("John Smith")
                .build();

        when(employeeService.list(companyId)).thenReturn(List.of(view));

        mockMvc.perform(get("/api/employees").header("X-Tenant-Id", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId").value("EMP-1001"));
    }

    @Test
    void shouldSearchEmployeeByInsuranceId() throws Exception {
        ViewDtos.EmployeeView view = ViewDtos.EmployeeView.builder()
                .id(UUID.randomUUID())
                .insuranceId("INS-123")
                .fullName("John Smith")
                .build();

        when(employeeService.getByInsuranceId("INS-123")).thenReturn(view);

        mockMvc.perform(get("/api/employees/search/{insuranceId}", "INS-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insuranceId").value("INS-123"));
    }

    @Test
    void shouldUpdateEmergencyAddress() throws Exception {
        UUID employeeId = UUID.randomUUID();
        AuthDtos.EmergencyAddressRequest request = new AuthDtos.EmergencyAddressRequest();
        request.setAddressLine1("100 Elm St");
        request.setCity("City");
        request.setState("State");
        request.setCountry("Country");
        request.setPostalCode("12345");
        request.setEmergencyContactName("Jane Doe");
        request.setEmergencyContactNumber("9876543210");

        mockMvc.perform(put("/api/employees/{id}/emergency-address", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk());
    }
}
