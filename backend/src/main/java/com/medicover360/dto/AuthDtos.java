package com.medicover360.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class AuthDtos {

    @Data
    public static class RegisterCompanyAdminRequest {
        @NotBlank
        private String companyName;
        @NotBlank
        private String registrationNumber;
        @Email
        private String companyEmail;
        @NotBlank
        private String companyPhone;
        @NotBlank
        private String companyAddress;
        @NotBlank
        private String firstName;
        @NotBlank
        private String lastName;
        @Email
        private String email;
        @NotBlank
        private String password;
        @NotBlank
        private String phone;
    }

    @Data
    public static class LoginRequest {
        @Email
        private String email;
        @NotBlank
        private String password;
    }

    @Data
    public static class TokenRefreshRequest {
        @NotBlank
        private String refreshToken;
    }

    @Data
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String role;
        private UUID userId;
        private UUID companyId;
    }

    @Data
    public static class CreatePackageRequest {
        @NotBlank
        private String packageName;
        @NotBlank
        private String packageDescription;
        @NotNull
        private BigDecimal totalCoverageAmount;
        @NotNull
        private LocalDate validFrom;
        @NotNull
        private LocalDate validTo;
        private boolean active = true;
    }

    @Data
    public static class AddEmployeeRequest {
        @NotBlank
        private String employeeId;
        @NotBlank
        private String firstName;
        @NotBlank
        private String lastName;
        @Email
        private String email;
        @NotBlank
        private String mobile;
        @NotNull
        private LocalDate dateOfJoining;
        private LocalDate dateOfRetirement;
        @NotNull
        private UUID packageId;
    }

    @Data
    public static class EmergencyAddressRequest {
        @NotBlank
        private String addressLine1;
        private String addressLine2;
        @NotBlank
        private String city;
        @NotBlank
        private String state;
        @NotBlank
        private String country;
        @NotBlank
        private String postalCode;
        @NotBlank
        private String emergencyContactName;
        @NotBlank
        private String emergencyContactNumber;
    }

    @Data
    public static class CreateClaimRequest {
        @NotBlank
        private String insuranceId;
        @NotBlank
        private String hospitalName;
        @NotBlank
        private String treatmentDescription;
        @NotNull
        private BigDecimal expenseAmount;
        @NotNull
        private LocalDate expenseDate;
        private String notes;
    }

    @Data
    public static class ClaimDecisionRequest {
        private String remarks;
    }

    @Data
    public static class CreateDoctorRequest {
        @NotBlank
        private String firstName;
        @NotBlank
        private String lastName;
        @Email
        private String email;
        @NotBlank
        private String password;
        @NotBlank
        private String phone;
        @NotBlank
        private String hospitalName;
        @NotBlank
        private String licenseNumber;
        private UUID companyId;
    }
}

