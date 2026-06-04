package com.medicover360;

import com.medicover360.domain.Company;
import com.medicover360.domain.Employee;
import com.medicover360.domain.HealthCard;
import com.medicover360.domain.InsurancePackage;
import com.medicover360.domain.User;
import com.medicover360.dto.ViewDtos;
import com.medicover360.repository.EmployeeRepository;
import com.medicover360.repository.HealthCardRepository;
import com.medicover360.service.HealthCardService;
import com.medicover360.service.ObjectStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class HealthCardServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private HealthCardRepository healthCardRepository;

    @Mock
    private ObjectStorageService objectStorageService;

    @InjectMocks
    private HealthCardService healthCardService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldGenerateHealthCard() {
        UUID employeeId = UUID.randomUUID();
        Company company = new Company();
        company.setName("Acme Corporation");
        InsurancePackage insurancePackage = new InsurancePackage();
        insurancePackage.setPackageName("Gold Plan");

        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setInsuranceId("INS-777");
        employee.setCompany(company);
        employee.setUser(user);
        employee.setEmployeeId("EMP-777");
        employee.setInsurancePackage(insurancePackage);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(objectStorageService.upload(any(String.class), any(byte[].class), eq("application/pdf"))).thenReturn("https://s3.example.com/healthcard.pdf");
        when(objectStorageService.presignedGetUrl(any(String.class))).thenReturn("https://s3.example.com/presigned.pdf");
        when(healthCardRepository.findByEmployeeId(employeeId)).thenReturn(Optional.empty());
        when(healthCardRepository.save(any(HealthCard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ViewDtos.HealthCardView view = healthCardService.generate(employeeId);

        assertThat(view.getInsuranceId()).isEqualTo("INS-777");
        assertThat(view.getS3Url()).isEqualTo("https://s3.example.com/healthcard.pdf");
        assertThat(view.getShareUrl()).isEqualTo("https://s3.example.com/presigned.pdf");
    }

    @Test
    void shouldGetExistingHealthCard() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee();
        employee.setInsuranceId("INS-888");

        HealthCard healthCard = new HealthCard();
        healthCard.setEmployee(employee);
        healthCard.setS3Key("health-cards/INS-888.pdf");
        healthCard.setS3Url("https://s3.example.com/healthcard.pdf");

        when(healthCardRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(healthCard));
        when(objectStorageService.presignedGetUrl("health-cards/INS-888.pdf")).thenReturn("https://s3.example.com/presigned.pdf");

        ViewDtos.HealthCardView view = healthCardService.getByEmployee(employeeId);

        assertThat(view.getInsuranceId()).isEqualTo("INS-888");
        assertThat(view.getShareUrl()).isEqualTo("https://s3.example.com/presigned.pdf");
    }
}
