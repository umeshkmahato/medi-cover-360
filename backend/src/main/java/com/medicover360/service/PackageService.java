package com.medicover360.service;

import com.medicover360.domain.Company;
import com.medicover360.domain.InsurancePackage;
import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import com.medicover360.repository.InsurancePackageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PackageService {

    private final InsurancePackageRepository packageRepository;
    private final CompanyRepository companyRepository;

    @CacheEvict(value = "packages", key = "#companyId")
    public ViewDtos.PackageView create(UUID companyId, AuthDtos.CreatePackageRequest req) {
        Company company = companyRepository.findById(companyId).orElseThrow(() -> new ApiException("Company not found"));
        InsurancePackage insurancePackage = new InsurancePackage();
        insurancePackage.setCompany(company);
        insurancePackage.setPackageName(req.getPackageName());
        insurancePackage.setPackageDescription(req.getPackageDescription());
        insurancePackage.setTotalCoverageAmount(req.getTotalCoverageAmount());
        insurancePackage.setValidFrom(req.getValidFrom());
        insurancePackage.setValidTo(req.getValidTo());
        insurancePackage.setActive(req.isActive());
        return toView(packageRepository.save(insurancePackage));
    }

    @Cacheable(value = "packages", key = "#companyId")
    public List<ViewDtos.PackageView> list(UUID companyId) {
        return packageRepository.findByCompanyId(companyId).stream().map(this::toView).toList();
    }

    @CacheEvict(value = "packages", key = "#companyId")
    public ViewDtos.PackageView update(UUID companyId, UUID id, AuthDtos.CreatePackageRequest req) {
        InsurancePackage insurancePackage = packageRepository.findById(id).orElseThrow(() -> new ApiException("Package not found"));
        if (!insurancePackage.getCompany().getId().equals(companyId)) {
            throw new ApiException("Package does not belong to tenant");
        }
        insurancePackage.setPackageName(req.getPackageName());
        insurancePackage.setPackageDescription(req.getPackageDescription());
        insurancePackage.setTotalCoverageAmount(req.getTotalCoverageAmount());
        insurancePackage.setValidFrom(req.getValidFrom());
        insurancePackage.setValidTo(req.getValidTo());
        insurancePackage.setActive(req.isActive());
        return toView(packageRepository.save(insurancePackage));
    }

    private ViewDtos.PackageView toView(InsurancePackage item) {
        return ViewDtos.PackageView.builder()
                .id(item.getId())
                .packageName(item.getPackageName())
                .packageDescription(item.getPackageDescription())
                .totalCoverageAmount(item.getTotalCoverageAmount())
                .validFrom(item.getValidFrom())
                .validTo(item.getValidTo())
                .active(item.isActive())
                .build();
    }
}

