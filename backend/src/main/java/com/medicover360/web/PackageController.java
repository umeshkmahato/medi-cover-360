package com.medicover360.web;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.service.PackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/packages")
@RequiredArgsConstructor
public class PackageController {

    private final PackageService packageService;

    @PostMapping
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ViewDtos.PackageView create(@RequestHeader("X-Tenant-Id") UUID companyId,
                                       @Valid @RequestBody AuthDtos.CreatePackageRequest req) {
        return packageService.create(companyId, req);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN','EMPLOYEE','DOCTOR')")
    public List<ViewDtos.PackageView> list(@RequestHeader("X-Tenant-Id") UUID companyId) {
        return packageService.list(companyId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ViewDtos.PackageView update(@RequestHeader("X-Tenant-Id") UUID companyId,
                                       @PathVariable("id") UUID id,
                                       @Valid @RequestBody AuthDtos.CreatePackageRequest req) {
        return packageService.update(companyId, id, req);
    }
}

