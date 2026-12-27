package com.caregrid.controller;

import com.caregrid.dto.ConsultationResponse;
import com.caregrid.dto.CreateConsultationRequest;
import com.caregrid.entity.ConsultationRecord;
import com.caregrid.entity.Prescription;
import com.caregrid.service.EhrService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ehr")
public class EhrController {
    @Autowired
    private EhrService ehrService;

    @PostMapping("/consultations")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ConsultationResponse> createConsultation(@Valid @RequestBody CreateConsultationRequest request) {

        return new ResponseEntity<>(ehrService.recordConsultationAndPrescription(request), HttpStatus.OK);
    }

    @GetMapping("/patient/{patientId}/history")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','DOCTOR')")
    public List<ConsultationRecord> getPatientHistory(@PathVariable("patientId") Long patientId) {

        return ehrService.getPatientMedicalHistory(patientId);
    }

    @GetMapping("/patient/{patientId}/prescription")
    @PreAuthorize("hasRole('HOSPITAL_ADMIN','DOCTOR','RECEPTIONIST')")
    public List<Prescription> getPatientPrescription(@PathVariable("patientId") Long patientId) {
        return ehrService.getPatientPrescriptionHistory(patientId);
    }

    @GetMapping("/prescription/{prescriptionId}")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','DOCTOR','RECEPTIONIST')")
    public Prescription getPrescription(@PathVariable("prescriptionId") Long prescriptionId) {
        return ehrService.getPrescriptionById(prescriptionId);
    }

    @GetMapping("/me/history")
    @PreAuthorize("hasRole('PATIENT')")
    public List<ConsultationRecord> getMyHistory(Authentication authentication) {
        Long currentUserid = (Long) authentication.getDetails();

        return ehrService.getMyMedicalHistory(currentUserid);

    }

    @GetMapping("/me/prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    public List<Prescription> getMyPrescriptions(Authentication authentication) {
        Long currentUserid = (Long) authentication.getDetails();
        return ehrService.getMyPrescriptionHistory(currentUserid);
    }
}
