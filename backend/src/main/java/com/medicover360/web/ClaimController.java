package com.medicover360.web;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.security.JwtService;
import com.medicover360.service.ClaimService;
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
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;
    private final JwtService jwtService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ViewDtos.ClaimView create(@RequestHeader("Authorization") String authHeader,
                                     @Valid @RequestBody AuthDtos.CreateClaimRequest req) {
        String token = authHeader.replace("Bearer ", "");
        return claimService.create(jwtService.extractUserId(token), req);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN','DOCTOR')")
    public List<ViewDtos.ClaimView> list(@RequestHeader("X-Tenant-Id") UUID companyId) {
        return claimService.listForCompany(companyId);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ViewDtos.ClaimView approve(@PathVariable("id") UUID id,
                                      @RequestHeader("X-User-Id") UUID userId,
                                      @RequestBody AuthDtos.ClaimDecisionRequest req) {
        return claimService.approve(id, userId, req.getRemarks());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ViewDtos.ClaimView reject(@PathVariable("id") UUID id,
                                     @RequestHeader("X-User-Id") UUID userId,
                                     @RequestBody AuthDtos.ClaimDecisionRequest req) {
        return claimService.reject(id, userId, req.getRemarks());
    }
}

