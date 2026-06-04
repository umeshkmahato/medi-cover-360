package com.medicover360;

import com.medicover360.domain.Doctor;
import com.medicover360.dto.AuthDtos;
import com.medicover360.service.DoctorService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = com.medicover360.web.DoctorController.class,
    excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class
    }
)
@AutoConfigureMockMvc(addFilters = false)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DoctorService doctorService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockBean
    private com.medicover360.security.JwtAuthFilter jwtAuthFilter;

    @Test
    void shouldCreateDoctor() throws Exception {
        AuthDtos.CreateDoctorRequest request = new AuthDtos.CreateDoctorRequest();
        request.setFirstName("Rita");
        request.setLastName("Wilson");
        request.setEmail("rita.wilson@example.com");
        request.setPassword("Doctor123!");
        request.setPhone("1112223333");
        request.setHospitalName("Central Hospital");
        request.setLicenseNumber("LIC-6789");

        Doctor doctor = new Doctor();
        doctor.setId(UUID.randomUUID());
        doctor.setHospitalName("Central Hospital");

        when(doctorService.create(any(AuthDtos.CreateDoctorRequest.class))).thenReturn(doctor);

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonUtils.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hospitalName").value("Central Hospital"));
    }

    @Test
    void shouldListDoctors() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setId(UUID.randomUUID());
        doctor.setHospitalName("North Clinic");

        when(doctorService.list()).thenReturn(List.of(doctor));

        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].hospitalName").value("North Clinic"));
    }
}
