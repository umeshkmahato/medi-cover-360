package com.medicover360.web;

import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.service.EmployeeService;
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
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ViewDtos.EmployeeView create(@RequestHeader("X-Tenant-Id") UUID companyId,
                                        @Valid @RequestBody AuthDtos.AddEmployeeRequest req) {
        return employeeService.addEmployee(companyId, req);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN','DOCTOR')")
    public List<ViewDtos.EmployeeView> list(@RequestHeader("X-Tenant-Id") UUID companyId) {
        return employeeService.list(companyId);
    }

    @GetMapping("/search/{insuranceId}")
    @PreAuthorize("hasAnyRole('DOCTOR','COMPANY_ADMIN')")
    public ViewDtos.EmployeeView searchByInsurance(@PathVariable("insuranceId") String insuranceId) {
        return employeeService.getByInsuranceId(insuranceId);
    }

    @PutMapping("/{id}/emergency-address")
    @PreAuthorize("hasAnyRole('EMPLOYEE','COMPANY_ADMIN')")
    public void updateEmergencyAddress(@PathVariable("id") UUID id, @Valid @RequestBody AuthDtos.EmergencyAddressRequest req) {
        employeeService.updateEmergencyAddress(id, req);
    }
}

