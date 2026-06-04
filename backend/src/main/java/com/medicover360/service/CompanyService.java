package com.medicover360.service;

import com.medicover360.domain.Company;
import com.medicover360.dto.ViewDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<ViewDtos.CompanyView> getAllCompanies() {
        return companyRepository.findAll().stream().map(this::toView).toList();
    }

    public ViewDtos.CompanyView updateCompany(UUID id, Company input) {
        Company company = companyRepository.findById(id).orElseThrow(() -> new ApiException("Company not found"));
        company.setName(input.getName());
        company.setPhone(input.getPhone());
        company.setAddress(input.getAddress());
        company.setActive(input.isActive());
        return toView(companyRepository.save(company));
    }

    public void toggleStatus(UUID id, boolean active) {
        Company company = companyRepository.findById(id).orElseThrow(() -> new ApiException("Company not found"));
        company.setActive(active);
        companyRepository.save(company);
    }

    private ViewDtos.CompanyView toView(Company company) {
        return ViewDtos.CompanyView.builder()
                .id(company.getId())
                .name(company.getName())
                .registrationNumber(company.getRegistrationNumber())
                .email(company.getEmail())
                .active(company.isActive())
                .build();
    }
}

