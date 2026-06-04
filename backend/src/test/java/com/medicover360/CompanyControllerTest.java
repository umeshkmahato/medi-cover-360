package com.medicover360;

import com.medicover360.dto.ViewDtos;
import com.medicover360.service.CompanyService;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = com.medicover360.web.CompanyController.class,
    excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
    }
)
@AutoConfigureMockMvc(addFilters = false)
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

        @MockBean
        private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldReturnCompaniesList() throws Exception {
        ViewDtos.CompanyView company = ViewDtos.CompanyView.builder()
                .id(UUID.randomUUID())
                .name("Acme")
                .registrationNumber("REG-123")
                .email("contact@acme.com")
                .active(true)
                .build();

        when(companyService.getAllCompanies()).thenReturn(List.of(company));

        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Acme"));
    }

    @Test
    void shouldUpdateCompany() throws Exception {
        UUID id = UUID.randomUUID();
        ViewDtos.CompanyView updatedView = ViewDtos.CompanyView.builder()
                .id(id)
                .name("New Name")
                .registrationNumber("REG-123")
                .email("new@acme.com")
                .active(false)
                .build();

        com.medicover360.domain.Company company = new com.medicover360.domain.Company();
        company.setName("New Name");
        company.setPhone("555-1234");
        company.setAddress("100 Main St");
        company.setActive(false);

        when(companyService.updateCompany(eq(id), any(com.medicover360.domain.Company.class))).thenReturn(updatedView);

        mockMvc.perform(put("/api/companies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    void shouldToggleCompanyStatus() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(put("/api/companies/{id}/status?active=false", id))
                .andExpect(status().isOk());
    }
}
