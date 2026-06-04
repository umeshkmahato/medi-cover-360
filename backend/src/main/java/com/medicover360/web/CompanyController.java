package com.medicover360.web;

import com.medicover360.domain.Company;
import com.medicover360.dto.ViewDtos;
import com.medicover360.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<ViewDtos.CompanyView> list() {
        return companyService.getAllCompanies();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ViewDtos.CompanyView update(@PathVariable("id") UUID id, @RequestBody Company company) {
        return companyService.updateCompany(id, company);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void status(@PathVariable("id") UUID id, @RequestParam boolean active) {
        companyService.toggleStatus(id, active);
    }
}

