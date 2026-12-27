package com.caregrid.service;

import com.caregrid.dto.PatientRequest;
import com.caregrid.entity.Patient;
import com.caregrid.entity.Role;
import com.caregrid.entity.User;
import com.caregrid.repository.PatientRepository;
import com.caregrid.repository.UserRepository;
import com.caregrid.tenant.TenantContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public PatientService(PatientRepository patientRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private Long currentTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Missing tenant Id");
        }
        return tenantId;
    }

    @Transactional
    public Patient createPatient(PatientRequest request) {
        Long tenantId = currentTenantId();

        if (patientRepository.existsByTenantIdAndPhone(tenantId, request.getPhone())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient already exists");
        }

        Long linkedUserId = null;
        //if portal credentials are provided,create user account first
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (request.getPassword() == null || request.getPassword().isBlank()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Password is blank");
            }
            String normalizedEmail = request.getEmail().toLowerCase();
            if (userRepository.existsByEmail(normalizedEmail)) {
              throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }

            User user = new User();
            user.setTenantId(tenantId);
            user.setEmail(normalizedEmail);
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setRole(Role.PATIENT);
            User savedUser = userRepository.save(user);
            linkedUserId = savedUser.getId();
        }
        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName().trim());
        patient.setTenantId(tenantId);
        patient.setUserId(linkedUserId);
        patient.setLastName(request.getLastName().trim());
        patient.setPhone(request.getPhone().trim());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setGender(request.getGender());
        return patientRepository.save(patient);

    }



    public List<Patient> getAllPatients() {
        return patientRepository.findAllByTenantIdOrderByCreatedAtDesc(currentTenantId());
    }

    public Patient getPatientById(Long patientId) {
        return patientRepository.findByIdAndTenantId(patientId, currentTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient Not Found"));
    }

    public List<Patient> searchPatientByName(String name) {
        Long tenantId = currentTenantId();
        String query = name.trim();
        return patientRepository.findAllByTenantIdAndFirstNameContainingIgnoreCaseOrTenantIdAndLastNameContainingIgnoreCase(tenantId, query, tenantId, query);
    }

    @Transactional
    public Patient updatePatient(Long patientId, PatientRequest request) {
        Patient patient = getPatientById(patientId);

        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setPhone(request.getPhone());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setGender(request.getGender());

        return patientRepository.save(patient);
    }

    @Transactional
    public void deletePatient(Long patientId) {
        Patient patient = getPatientById(patientId);
        patientRepository.delete(patient);
    }


}
