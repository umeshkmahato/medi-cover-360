package com.medicover360;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.service.PackageService;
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
        controllers = com.medicover360.web.PackageController.class,
        excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class PackageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PackageService packageService;

        @MockBean
        private JpaMetamodelMappingContext jpaMetamodelMappingContext;

        @MockBean
        private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldCreatePackage() throws Exception {
        UUID companyId = UUID.randomUUID();
        AuthDtos.CreatePackageRequest request = new AuthDtos.CreatePackageRequest();
        request.setPackageName("Gold Plan");
        request.setPackageDescription("Best coverage");
        request.setTotalCoverageAmount(BigDecimal.valueOf(150000));
        request.setValidFrom(LocalDate.now());
        request.setValidTo(LocalDate.now().plusYears(1));
        request.setActive(true);

        ViewDtos.PackageView view = ViewDtos.PackageView.builder()
                .id(UUID.randomUUID())
                .packageName("Gold Plan")
                .packageDescription("Best coverage")
                .totalCoverageAmount(BigDecimal.valueOf(150000))
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .active(true)
                .build();

        when(packageService.create(eq(companyId), any(AuthDtos.CreatePackageRequest.class))).thenReturn(view);

        mockMvc.perform(post("/api/packages")
                        .header("X-Tenant-Id", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.packageName").value("Gold Plan"));
    }

    @Test
    void shouldListPackages() throws Exception {
        UUID companyId = UUID.randomUUID();
        ViewDtos.PackageView view = ViewDtos.PackageView.builder()
                .id(UUID.randomUUID())
                .packageName("Silver Plan")
                .build();

        when(packageService.list(companyId)).thenReturn(List.of(view));

        mockMvc.perform(get("/api/packages").header("X-Tenant-Id", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].packageName").value("Silver Plan"));
    }

    @Test
    void shouldUpdatePackage() throws Exception {
        UUID companyId = UUID.randomUUID();
        UUID packageId = UUID.randomUUID();

        AuthDtos.CreatePackageRequest request = new AuthDtos.CreatePackageRequest();
        request.setPackageName("Platinum Plan");
        request.setPackageDescription("Premium coverage");
        request.setTotalCoverageAmount(BigDecimal.valueOf(250000));
        request.setValidFrom(LocalDate.now());
        request.setValidTo(LocalDate.now().plusYears(1));
        request.setActive(true);

        ViewDtos.PackageView view = ViewDtos.PackageView.builder()
                .id(packageId)
                .packageName("Platinum Plan")
                .packageDescription("Premium coverage")
                .active(true)
                .build();

        when(packageService.update(eq(companyId), eq(packageId), any(AuthDtos.CreatePackageRequest.class))).thenReturn(view);

        mockMvc.perform(put("/api/packages/{id}", packageId)
                        .header("X-Tenant-Id", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.packageName").value("Platinum Plan"));
    }
}
