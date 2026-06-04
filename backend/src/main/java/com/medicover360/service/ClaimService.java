package com.medicover360.service;

import com.medicover360.domain.Approval;
import com.medicover360.domain.ClaimStatus;
import com.medicover360.domain.Doctor;
import com.medicover360.domain.Employee;
import com.medicover360.domain.EmployeeInsurance;
import com.medicover360.domain.ExpenseClaim;
import com.medicover360.domain.User;
import com.medicover360.dto.AuthDtos;
import com.medicover360.dto.ViewDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.ApprovalRepository;
import com.medicover360.repository.DoctorRepository;
import com.medicover360.repository.EmployeeInsuranceRepository;
import com.medicover360.repository.EmployeeRepository;
import com.medicover360.repository.ExpenseClaimRepository;
import com.medicover360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ExpenseClaimRepository claimRepository;
    private final EmployeeRepository employeeRepository;
    private final DoctorRepository doctorRepository;
    private final EmployeeInsuranceRepository insuranceRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    @Transactional
    public ViewDtos.ClaimView create(UUID doctorUserId, AuthDtos.CreateClaimRequest req) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId).orElseThrow(() -> new ApiException("Doctor not found"));
        Employee employee = employeeRepository.findByInsuranceId(req.getInsuranceId())
                .orElseThrow(() -> new ApiException("Employee not found"));

        ExpenseClaim claim = new ExpenseClaim();
        claim.setDoctor(doctor);
        claim.setEmployee(employee);
        claim.setCompany(employee.getCompany());
        claim.setHospitalName(req.getHospitalName());
        claim.setTreatmentDescription(req.getTreatmentDescription());
        claim.setExpenseAmount(req.getExpenseAmount());
        claim.setExpenseDate(req.getExpenseDate());
        claim.setNotes(req.getNotes());
        claim = claimRepository.save(claim);

        return toView(claim);
    }

    public List<ViewDtos.ClaimView> listForCompany(UUID companyId) {
        return claimRepository.findByCompanyId(companyId).stream().map(this::toView).toList();
    }

    public List<ViewDtos.ClaimView> listForDoctor(UUID doctorId) {
        return claimRepository.findByDoctorId(doctorId).stream().map(this::toView).toList();
    }

    @Transactional
    @CacheEvict(value = "balance", allEntries = true)
    public ViewDtos.ClaimView approve(UUID claimId, UUID approverUserId, String remarks) {
        ExpenseClaim claim = claimRepository.findById(claimId).orElseThrow(() -> new ApiException("Claim not found"));
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new ApiException("Claim already actioned");
        }

        EmployeeInsurance insurance = insuranceRepository.findByEmployeeId(claim.getEmployee().getId())
                .orElseThrow(() -> new ApiException("Insurance ledger not found"));
        if (insurance.getRemainingCoverage().compareTo(claim.getExpenseAmount()) < 0) {
            throw new ApiException("Insufficient coverage");
        }

        insurance.setUsedCoverage(insurance.getUsedCoverage().add(claim.getExpenseAmount()));
        insurance.setRemainingCoverage(insurance.getRemainingCoverage().subtract(claim.getExpenseAmount()));
        insuranceRepository.save(insurance);

        User approver = userRepository.findById(approverUserId).orElseThrow(() -> new ApiException("Approver not found"));
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setApprovedBy(approver);
        claim.setRemarks(remarks);
        claim.setApprovedAt(Instant.now());
        claimRepository.save(claim);

        Approval approval = new Approval();
        approval.setClaim(claim);
        approval.setActionedBy(approver);
        approval.setAction("APPROVE");
        approval.setRemarks(remarks);
        approvalRepository.save(approval);

        return toView(claim);
    }

    @Transactional
    public ViewDtos.ClaimView reject(UUID claimId, UUID approverUserId, String remarks) {
        ExpenseClaim claim = claimRepository.findById(claimId).orElseThrow(() -> new ApiException("Claim not found"));
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new ApiException("Claim already actioned");
        }

        User approver = userRepository.findById(approverUserId).orElseThrow(() -> new ApiException("Approver not found"));
        claim.setStatus(ClaimStatus.REJECTED);
        claim.setApprovedBy(approver);
        claim.setRemarks(remarks);
        claim.setApprovedAt(Instant.now());
        claimRepository.save(claim);

        Approval approval = new Approval();
        approval.setClaim(claim);
        approval.setActionedBy(approver);
        approval.setAction("REJECT");
        approval.setRemarks(remarks);
        approvalRepository.save(approval);

        return toView(claim);
    }

    private ViewDtos.ClaimView toView(ExpenseClaim claim) {
        return ViewDtos.ClaimView.builder()
                .id(claim.getId())
                .insuranceId(claim.getEmployee().getInsuranceId())
                .employeeName(claim.getEmployee().getUser().getFirstName() + " " + claim.getEmployee().getUser().getLastName())
                .hospitalName(claim.getHospitalName())
                .amount(claim.getExpenseAmount())
                .status(claim.getStatus())
                .approvedBy(claim.getApprovedBy() != null ? claim.getApprovedBy().getEmail() : null)
                .remarks(claim.getRemarks())
                .approvedAt(claim.getApprovedAt())
                .build();
    }
}
