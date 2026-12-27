package com.caregrid.controller;

import com.caregrid.dto.AppointmentRequest;
import com.caregrid.entity.Appointment;
import com.caregrid.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST')")
    public ResponseEntity<Appointment> createAppointment(@Valid @RequestBody AppointmentRequest request) {

        Appointment appointment = appointmentService.createAppointment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST')")
    public ResponseEntity<List<Appointment>> getAllAppointments() {

        return  ResponseEntity.status(HttpStatus.OK).body(appointmentService.getAllAppointments());
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST','DOCTOR')")
    public ResponseEntity<List<Appointment>> getAllDoctorId(@PathVariable("doctorId") Long doctorId) {
        List<Appointment> allAppointmentByDoctorId = appointmentService.getAllAppointmentByDoctorId(doctorId);
        return ResponseEntity.status(HttpStatus.OK).body(allAppointmentByDoctorId);
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMIN','RECEPTIONIST','DOCTOR')")
    public ResponseEntity<List<Appointment>> getAllPatientId(@PathVariable("patientId") Long patientId) {

        return ResponseEntity.status(HttpStatus.OK).body(appointmentService.getAllAppointmentByPatientId(patientId));

    }
}
