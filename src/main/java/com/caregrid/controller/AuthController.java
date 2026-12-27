package com.caregrid.controller;


import com.caregrid.dto.AddStaffDto;
import com.caregrid.dto.AuthResponse;
import com.caregrid.dto.LoginRequest;
import com.caregrid.dto.RegisterHospitalRequest;
import com.caregrid.entity.User;
import com.caregrid.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/onboard-hospital")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AuthResponse> onboardHospital(@Valid @RequestBody RegisterHospitalRequest request) {
        return ResponseEntity.ok(authService.registerHospital(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/add-staff")
    @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public ResponseEntity<?> addStaff(@RequestBody AddStaffDto request) {
        User created = authService.createStaffUser(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPassword(),
                request.getRole()
        );
        return new ResponseEntity(created, HttpStatus.OK);
    }
}
