package com.medicover360.web;

import com.medicover360.dto.ViewDtos;
import com.medicover360.service.HealthCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/health-cards")
@RequiredArgsConstructor
public class HealthCardController {

    private final HealthCardService healthCardService;

    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','COMPANY_ADMIN')")
    public ViewDtos.HealthCardView getByEmployee(@PathVariable("employeeId") UUID employeeId) {
        return healthCardService.getByEmployee(employeeId);
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('EMPLOYEE','COMPANY_ADMIN')")
    public ViewDtos.HealthCardView generate(@RequestParam UUID employeeId) {
        return healthCardService.generate(employeeId);
    }
}

