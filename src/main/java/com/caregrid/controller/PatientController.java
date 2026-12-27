package com.caregrid.controller;

import com.caregrid.dto.PatientRequest;
import com.caregrid.entity.Patient;
import com.caregrid.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    private final PatientService patientService;

    @Autowired
    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST')")
    public ResponseEntity<Patient> createPatient(@RequestBody PatientRequest request) {


        return ResponseEntity.status(HttpStatus.CREATED)
                .body(patientService.createPatient(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST','DOCTOR')")
    public ResponseEntity<List<Patient>> getAllPatients() {

        return ResponseEntity.status(HttpStatus.OK)
                .body(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST','DOCTOR')")
    public Patient getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST','DOCTOR')")
    public ResponseEntity<List<Patient>> searchPatients(@RequestParam String name) {

        return ResponseEntity.status(HttpStatus.OK).body(patientService.searchPatientByName(name));

    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST')")
    public ResponseEntity<Patient> updatePatient(@PathVariable Long id, @RequestBody PatientRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(patientService.updatePatient(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public ResponseEntity<Patient> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
