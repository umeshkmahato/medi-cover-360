package com.medicover360;

import com.medicover360.domain.Approval;
import com.medicover360.domain.ClaimStatus;
import com.medicover360.domain.Doctor;
import com.medicover360.domain.Employee;
import com.medicover360.domain.EmployeeInsurance;
import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import com.medicover360.domain.ExpenseClaim;
import com.medicover360.dto.AuthDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.ApprovalRepository;
import com.medicover360.repository.DoctorRepository;
import com.medicover360.repository.EmployeeInsuranceRepository;
import com.medicover360.repository.EmployeeRepository;
import com.medicover360.repository.ExpenseClaimRepository;
import com.medicover360.repository.UserRepository;
import com.medicover360.service.ClaimService;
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

class ClaimServiceTest {

    @Mock
    private ExpenseClaimRepository claimRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private EmployeeInsuranceRepository insuranceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApprovalRepository approvalRepository;

    @InjectMocks
    private ClaimService claimService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateClaim() {
        UUID doctorUserId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();

        Doctor doctor = new Doctor();
        User doctorUser = new User();
        doctorUser.setId(doctorUserId);
        doctor.setUser(doctorUser);
        doctor.setId(UUID.randomUUID());

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setInsuranceId("INS-123");
        employee.setCompany(new com.medicover360.domain.Company());
        employee.setUser(new User());
        employee.getUser().setFirstName("John");
        employee.getUser().setLastName("Smith");

        when(doctorRepository.findByUserId(doctorUserId)).thenReturn(Optional.of(doctor));
        when(employeeRepository.findByInsuranceId("INS-123")).thenReturn(Optional.of(employee));
        when(claimRepository.save(any(ExpenseClaim.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthDtos.CreateClaimRequest request = new AuthDtos.CreateClaimRequest();
        request.setInsuranceId("INS-123");
        request.setHospitalName("City Hospital");
        request.setTreatmentDescription("Treatment");
        request.setExpenseAmount(BigDecimal.valueOf(500));
        request.setExpenseDate(LocalDate.now());
        request.setNotes("None");

        var view = claimService.create(doctorUserId, request);

        assertThat(view.getInsuranceId()).isEqualTo("INS-123");
        assertThat(view.getHospitalName()).isEqualTo("City Hospital");
    }

    @Test
    void shouldApproveClaimWhenCoverageIsSufficient() {
        UUID claimId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setInsuranceId("INS-456");
        employee.setUser(new User());
        employee.getUser().setFirstName("John");
        employee.getUser().setLastName("Doe");

        ExpenseClaim claim = new ExpenseClaim();
        claim.setId(claimId);
        claim.setStatus(ClaimStatus.PENDING);
        claim.setExpenseAmount(BigDecimal.valueOf(100));
        claim.setEmployee(employee);

        EmployeeInsurance insurance = new EmployeeInsurance();
        insurance.setEmployee(employee);
        insurance.setRemainingCoverage(BigDecimal.valueOf(200));
        insurance.setUsedCoverage(BigDecimal.ZERO);

        User approver = new User();
        approver.setId(approverId);
        approver.setEmail("approver@example.com");

        when(claimRepository.findById(claimId)).thenReturn(Optional.of(claim));
        when(insuranceRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(insurance));
        when(userRepository.findById(approverId)).thenReturn(Optional.of(approver));
        when(claimRepository.save(any(ExpenseClaim.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(approvalRepository.save(any(Approval.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var view = claimService.approve(claimId, approverId, "Approved");

        assertThat(view.getRemarks()).isEqualTo("Approved");
        assertThat(view.getApprovedBy()).isEqualTo("approver@example.com");
        assertThat(insurance.getRemainingCoverage()).isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    void shouldRejectClaim() {
        UUID claimId = UUID.randomUUID();
        UUID approverId = UUID.randomUUID();

        ExpenseClaim claim = new ExpenseClaim();
        claim.setId(claimId);
        claim.setStatus(ClaimStatus.PENDING);
        Employee employee = new Employee();
        employee.setInsuranceId("INS-999");
        claim.setEmployee(employee);

        User approver = new User();
        approver.setId(approverId);
        approver.setEmail("approver@example.com");

        when(claimRepository.findById(claimId)).thenReturn(Optional.of(claim));
        when(userRepository.findById(approverId)).thenReturn(Optional.of(approver));
        when(claimRepository.save(any(ExpenseClaim.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(approvalRepository.save(any(Approval.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var view = claimService.reject(claimId, approverId, "Rejected");

        assertThat(view.getRemarks()).isEqualTo("Rejected");
        assertThat(view.getApprovedBy()).isEqualTo("approver@example.com");
    }

    @Test
    void shouldFailApproveWhenClaimAlreadyActioned() {
        UUID claimId = UUID.randomUUID();
        ExpenseClaim claim = new ExpenseClaim();
        claim.setId(claimId);
        claim.setStatus(ClaimStatus.APPROVED);

        when(claimRepository.findById(claimId)).thenReturn(Optional.of(claim));

        assertThatThrownBy(() -> claimService.approve(claimId, UUID.randomUUID(), "OK"))
                .isInstanceOf(ApiException.class)
                .hasMessage("Claim already actioned");
    }
}
