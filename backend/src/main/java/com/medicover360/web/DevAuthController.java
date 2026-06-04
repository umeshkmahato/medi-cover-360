package com.medicover360.web;

import com.medicover360.dto.AuthDtos;
import com.medicover360.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Profile({"local", "dev", "test"})
@RequiredArgsConstructor
public class DevAuthController {

    private final AuthService authService;

    @PostMapping("/token")
    public ResponseEntity<AuthDtos.AuthResponse> generateDevToken(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        if (!"superadmin".equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(authService.generateTokenForSuperAdmin());
    }
}
