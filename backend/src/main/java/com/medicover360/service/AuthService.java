package com.medicover360.service;

import com.medicover360.domain.Company;
import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import com.medicover360.dto.AuthDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import com.medicover360.repository.RoleRepository;
import com.medicover360.repository.UserRepository;
import com.medicover360.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final CompanyRepository companyRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    @Transactional
    public AuthDtos.AuthResponse registerCompanyAdmin(AuthDtos.RegisterCompanyAdminRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new ApiException("Email already in use");
        }

        Company company = new Company();
        company.setName(req.getCompanyName());
        company.setRegistrationNumber(req.getRegistrationNumber());
        company.setEmail(req.getCompanyEmail());
        company.setPhone(req.getCompanyPhone());
        company.setAddress(req.getCompanyAddress());
        company = companyRepository.save(company);

        Role companyAdminRole = roleRepository.findByName(RoleName.COMPANY_ADMIN)
                .orElseThrow(() -> new ApiException("Role not seeded"));

        User user = new User();
        user.setCompany(company);
        user.setRole(companyAdminRole);
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user = userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        User user = userRepository.findByEmail(req.getEmail()).orElseThrow(() -> new ApiException("Invalid credentials"));
        if (!user.isApproved()) {
            throw new ApiException("User approval pending");
        }
        return buildAuthResponse(user);
    }

    public AuthDtos.AuthResponse refresh(AuthDtos.TokenRefreshRequest req) {
        String email = jwtService.extractEmail(req.getRefreshToken());
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("Invalid refresh token"));
        return buildAuthResponse(user);
    }

    public AuthDtos.AuthResponse generateTokenForSuperAdmin() {
        User user = userRepository.findByEmail("superadmin@medicover365.com")
                .orElseThrow(() -> new ApiException("Super admin account not found"));

        if (user.getRole() == null || user.getRole().getName() != RoleName.SUPER_ADMIN) {
            throw new ApiException("Super admin account is not configured correctly");
        }

        return buildAuthResponse(user);
    }

    public void logout(String token) {
        tokenBlacklistService.blacklist(token, Duration.ofMinutes(30));
    }

    private AuthDtos.AuthResponse buildAuthResponse(User user) {
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setAccessToken(jwtService.generateAccessToken(user));
        response.setRefreshToken(jwtService.generateRefreshToken(user));
        response.setRole(user.getRole().getName().name());
        response.setUserId(user.getId());
        response.setCompanyId(user.getCompany() != null ? user.getCompany().getId() : null);
        return response;
    }
}

