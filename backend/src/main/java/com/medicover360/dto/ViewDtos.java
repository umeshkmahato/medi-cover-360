package com.medicover360.dto;

import com.medicover360.domain.ClaimStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class ViewDtos {

    @Data
    @Builder
    public static class CompanyView {
        private UUID id;
        private String name;
        private String registrationNumber;
        private String email;
        private boolean active;
    }

    @Data
    @Builder
    public static class PackageView {
        private UUID id;
        private String packageName;
        private String packageDescription;
        private BigDecimal totalCoverageAmount;
        private LocalDate validFrom;
        private LocalDate validTo;
        private boolean active;
    }

    @Data
    @Builder
    public static class EmployeeView {
        private UUID id;
        private String employeeId;
        private String insuranceId;
        private String fullName;
        private String email;
        private String packageName;
        private BigDecimal remainingCoverage;
        private boolean approved;
    }

    @Data
    @Builder
    public static class ClaimView {
        private UUID id;
        private String insuranceId;
        private String employeeName;
        private String hospitalName;
        private BigDecimal amount;
        private ClaimStatus status;
        private String approvedBy;
        private String remarks;
        private Instant approvedAt;
    }

    @Data
    @Builder
    public static class HealthCardView {
        private UUID employeeId;
        private String insuranceId;
        private String s3Url;
        private String shareUrl;
    }
}

