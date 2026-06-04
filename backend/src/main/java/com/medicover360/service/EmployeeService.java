package com.medicover360.service;

import com.medicover360.domain.Company;
import com.medicover360.domain.Employee;
import com.medicover360.domain.EmployeeInsurance;
import com.medicover360.domain.EmergencyAddress;
import com.medicover360.domain.InsurancePackage;
import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import com.medicover360.repository.EmployeeInsuranceRepository;
import com.medicover360.repository.EmployeeRepository;
import com.medicover360.repository.EmergencyAddressRepository;
import com.medicover360.repository.InsurancePackageRepository;
import com.medicover360.repository.RoleRepository;
import com.medicover360.repository.UserRepository;
import com.medicover360.util.InsuranceIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeInsuranceRepository employeeInsuranceRepository;
    private final EmergencyAddressRepository emergencyAddressRepository;
    private final InsurancePackageRepository packageRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InsuranceIdGenerator insuranceIdGenerator;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ViewDtos.EmployeeView addEmployee(UUID companyId, AuthDtos.AddEmployeeRequest req) {
        Company company = companyRepository.findById(companyId).orElseThrow(() -> new ApiException("Company not found"));
        InsurancePackage insurancePackage = packageRepository.findById(req.getPackageId())
                .orElseThrow(() -> new ApiException("Insurance package not found"));

        Role employeeRole = roleRepository.findByName(RoleName.EMPLOYEE)
                .orElseThrow(() -> new ApiException("Role not seeded"));

        User user = new User();
        user.setCompany(company);
        user.setRole(employeeRole);
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getMobile());
        user.setPassword(passwordEncoder.encode("Welcome@123"));
        user.setApproved(false);
        user = userRepository.save(user);

        Employee employee = new Employee();
        employee.setCompany(company);
        employee.setUser(user);
        employee.setEmployeeId(req.getEmployeeId());
        employee.setInsuranceId(insuranceIdGenerator.generate());
        employee.setDateOfJoining(req.getDateOfJoining());
        employee.setDateOfRetirement(req.getDateOfRetirement());
        employee.setInsurancePackage(insurancePackage);
        employee = employeeRepository.save(employee);

        EmployeeInsurance insurance = new EmployeeInsurance();
        insurance.setEmployee(employee);
        insurance.setTotalCoverage(insurancePackage.getTotalCoverageAmount());
        insurance.setRemainingCoverage(insurancePackage.getTotalCoverageAmount());
        employeeInsuranceRepository.save(insurance);

        return toView(employee, insurance);
    }

    public List<ViewDtos.EmployeeView> list(UUID companyId) {
        return employeeRepository.findByCompanyId(companyId).stream().map(employee -> {
            EmployeeInsurance insurance = employeeInsuranceRepository.findByEmployeeId(employee.getId()).orElseThrow();
            return toView(employee, insurance);
        }).toList();
    }

    @Cacheable(value = "balance", key = "#insuranceId")
    public ViewDtos.EmployeeView getByInsuranceId(String insuranceId) {
        Employee employee = employeeRepository.findByInsuranceId(insuranceId)
                .orElseThrow(() -> new ApiException("Employee not found"));
        EmployeeInsurance insurance = employeeInsuranceRepository.findByEmployeeId(employee.getId()).orElseThrow();
        return toView(employee, insurance);
    }

    @Transactional
    public void updateEmergencyAddress(UUID employeeId, AuthDtos.EmergencyAddressRequest req) {
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new ApiException("Employee not found"));
        EmergencyAddress address = emergencyAddressRepository.findByEmployeeId(employeeId).orElse(new EmergencyAddress());
        address.setEmployee(employee);
        address.setAddressLine1(req.getAddressLine1());
        address.setAddressLine2(req.getAddressLine2());
        address.setCity(req.getCity());
        address.setState(req.getState());
        address.setCountry(req.getCountry());
        address.setPostalCode(req.getPostalCode());
        address.setEmergencyContactName(req.getEmergencyContactName());
        address.setEmergencyContactNumber(req.getEmergencyContactNumber());
        emergencyAddressRepository.save(address);
    }

    private ViewDtos.EmployeeView toView(Employee employee, EmployeeInsurance insurance) {
        return ViewDtos.EmployeeView.builder()
                .id(employee.getId())
                .employeeId(employee.getEmployeeId())
                .insuranceId(employee.getInsuranceId())
                .fullName(employee.getUser().getFirstName() + " " + employee.getUser().getLastName())
                .email(employee.getUser().getEmail())
                .packageName(employee.getInsurancePackage().getPackageName())
                .remainingCoverage(insurance.getRemainingCoverage())
                .approved(employee.getUser().isApproved())
                .build();
    }
}
