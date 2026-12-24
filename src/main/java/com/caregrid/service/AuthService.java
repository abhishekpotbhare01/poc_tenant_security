package com.caregrid.service;

import com.caregrid.dto.AuthResponse;
import com.caregrid.dto.LoginRequest;
import com.caregrid.dto.RegisterHospitalRequest;
import com.caregrid.entity.Role;
import com.caregrid.entity.Tenant;
import com.caregrid.entity.User;
import com.caregrid.repository.TenantRepository;
import com.caregrid.repository.UserRepository;
import com.caregrid.security.JwtService;
import com.caregrid.tenant.TenantContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    public AuthService(TenantRepository tenantRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerHospital(RegisterHospitalRequest request) {
        if (userRepository.existsByEmail(request.getAdminEmail().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already exists");
        }
        //create tenant
        Tenant tenant = new Tenant();
        tenant.setHospitalName(request.getHospitalName());
        tenant.setCity(request.getCity());
        tenant = tenantRepository.save(tenant);

        //create default admin user
        User admin = new User();
        admin.setTenantId(tenant.getId());
        admin.setFirstName(request.getAdminName());
        admin.setEmail(request.getAdminEmail());
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setRole(Role.HOSPITAL_ADMIN);
        admin = userRepository.save(admin);

        String token = jwtService.generateToken(admin.getId(), tenant.getId(), admin.getEmail(), admin.getRole());
        return new AuthResponse(token, admin.getId(), admin.getFirstName(),null,admin.getEmail(), admin.getRole(), tenant.getId(), tenant.getHospitalName());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email id"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        Tenant tenant = tenantRepository.findById(user.getTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found"));

        if (!tenant.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hospital subscription not active");
        }
        String token = jwtService.generateToken(user.getId(), tenant.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole(), tenant.getId(), tenant.getHospitalName());
    }

    public User createStaffUser(String firstName,String lastName, String email,String rawPassword,Role role){

        Long tenantId= TenantContext.getTenantId();
        if(tenantId==null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Missing tenant context");
        }

        if(userRepository.existsByEmail(email.toLowerCase())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already in use");
        }

        User staff=new User();
        staff.setTenantId(tenantId);
        staff.setFirstName(firstName);
        staff.setLastName(lastName);
        staff.setEmail(email);
        staff.setPasswordHash(passwordEncoder.encode(rawPassword));
        staff.setRole(role);

        return userRepository.save(staff);
    }


}
