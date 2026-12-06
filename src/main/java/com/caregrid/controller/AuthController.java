package com.caregrid.controller;


import com.caregrid.dto.AuthResponse;
import com.caregrid.dto.LoginRequest;
import com.caregrid.dto.RegisterHospitalRequest;
import com.caregrid.entity.Role;
import com.caregrid.entity.User;
import com.caregrid.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/onboard-hospital")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AuthResponse> onboardHospital(@Valid @RequestBody RegisterHospitalRequest request){
        return ResponseEntity.ok(authService.registerHospital(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public ResponseEntity<?> addStaff(@RequestBody Map<String,String> request){
        User created=authService.createStaffUser(
                request.get("fullName"),
                request.get("email"),
                request.get("password"),
                Role.valueOf( request.get("role"))
        );
        return ResponseEntity.ok(Map.of(
                "id",created.getId(),
                "fullName",created.getFullName(),
                "email",created.getEmail(),
                "role",created.getRole(),
                "tenantId",created.getTenantId()
        ));
    }
}
