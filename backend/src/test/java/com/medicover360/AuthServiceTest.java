package com.medicover360;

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
import com.medicover360.service.AuthService;
import com.medicover360.service.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldRegisterCompanyAdmin() {
        AuthDtos.RegisterCompanyAdminRequest request = new AuthDtos.RegisterCompanyAdminRequest();
        request.setCompanyName("Acme Corp");
        request.setRegistrationNumber("REG-123");
        request.setCompanyEmail("company@acme.com");
        request.setCompanyPhone("1234567890");
        request.setCompanyAddress("1 Acme Way");
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setEmail("jane.doe@acme.com");
        request.setPassword("Secret123!");
        request.setPhone("9876543210");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Role role = new Role();
        role.setId(UUID.randomUUID());
        role.setName(RoleName.COMPANY_ADMIN);
        when(roleRepository.findByName(RoleName.COMPANY_ADMIN)).thenReturn(Optional.of(role));

        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");

        AuthDtos.AuthResponse response = authService.registerCompanyAdmin(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(response.getRole()).isEqualTo("COMPANY_ADMIN");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldFailWhenRegisterEmailAlreadyExists() {
        AuthDtos.RegisterCompanyAdminRequest request = new AuthDtos.RegisterCompanyAdminRequest();
        request.setEmail("duplicate@example.com");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> authService.registerCompanyAdmin(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Email already in use");
    }

    @Test
    void shouldLoginWhenUserApproved() {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setEmail("jane.doe@acme.com");
        request.setPassword("Secret123!");

        User user = new User();
        user.setEmail(request.getEmail());
        user.setApproved(true);
        Role role = new Role();
        role.setName(RoleName.COMPANY_ADMIN);
        user.setRole(role);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn("access-token");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");

        AuthDtos.AuthResponse response = authService.login(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRole()).isEqualTo("COMPANY_ADMIN");
    }

    @Test
    void shouldFailLoginWhenNotApproved() {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setEmail("jane.doe@acme.com");
        request.setPassword("Secret123!");

        User user = new User();
        user.setEmail(request.getEmail());
        user.setApproved(false);
        Role role = new Role();
        role.setName(RoleName.COMPANY_ADMIN);
        user.setRole(role);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("User approval pending");
    }

    @Test
    void shouldRefreshToken() {
        AuthDtos.TokenRefreshRequest request = new AuthDtos.TokenRefreshRequest();
        request.setRefreshToken("refresh-token");

        User user = new User();
        user.setEmail("jane.doe@acme.com");
        Role role = new Role();
        role.setName(RoleName.COMPANY_ADMIN);
        user.setRole(role);

        when(jwtService.extractEmail(request.getRefreshToken())).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn("access-token");
        when(jwtService.generateRefreshToken(user)).thenReturn("new-refresh-token");

        AuthDtos.AuthResponse response = authService.refresh(request);

        assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
    }

    @Test
    void shouldLogout() {
        doNothing().when(tokenBlacklistService).blacklist(any(String.class), any());
        authService.logout("token-value");
        verify(tokenBlacklistService).blacklist(eq("token-value"), any());
    }
}
