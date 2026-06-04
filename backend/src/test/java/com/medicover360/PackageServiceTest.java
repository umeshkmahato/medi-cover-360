package com.medicover360;

import com.medicover360.domain.Company;
import com.medicover360.domain.InsurancePackage;
import com.medicover360.dto.AuthDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import com.medicover360.repository.InsurancePackageRepository;
import com.medicover360.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class PackageServiceTest {

    @Mock
    private InsurancePackageRepository packageRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private PackageService packageService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreatePackageForCompany() {
        UUID companyId = UUID.randomUUID();

        AuthDtos.CreatePackageRequest request = new AuthDtos.CreatePackageRequest();
        request.setPackageName("Starter Plan");
        request.setPackageDescription("Basic coverage");
        request.setTotalCoverageAmount(BigDecimal.valueOf(50000));
        request.setValidFrom(LocalDate.now());
        request.setValidTo(LocalDate.now().plusMonths(6));
        request.setActive(true);

        Company company = new Company();
        company.setId(companyId);

        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        when(packageRepository.save(any(InsurancePackage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var view = packageService.create(companyId, request);

        assertThat(view.getPackageName()).isEqualTo("Starter Plan");
        assertThat(view.isActive()).isTrue();
    }

    @Test
    void shouldFailToUpdatePackageIfCompanyMismatch() {
        UUID companyId = UUID.randomUUID();
        UUID packageId = UUID.randomUUID();

        InsurancePackage insurancePackage = new InsurancePackage();
        Company otherCompany = new Company();
        otherCompany.setId(UUID.randomUUID());
        insurancePackage.setCompany(otherCompany);

        AuthDtos.CreatePackageRequest request = new AuthDtos.CreatePackageRequest();
        request.setPackageName("Premium Plan");
        request.setPackageDescription("Upgraded coverage");
        request.setTotalCoverageAmount(BigDecimal.TEN);
        request.setValidFrom(LocalDate.now());
        request.setValidTo(LocalDate.now().plusDays(1));

        when(packageRepository.findById(packageId)).thenReturn(Optional.of(insurancePackage));

        assertThatThrownBy(() -> packageService.update(companyId, packageId, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Package does not belong to tenant");
    }
}
