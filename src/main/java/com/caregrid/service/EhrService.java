package com.caregrid.service;

import com.caregrid.dto.ConsultationResponse;
import com.caregrid.dto.CreateConsultationRequest;
import com.caregrid.dto.MedicineItemRequest;
import com.caregrid.entity.*;
import com.caregrid.repository.AppointmentRepository;
import com.caregrid.repository.ConsultationRecordRepository;
import com.caregrid.repository.PatientRepository;
import com.caregrid.repository.PrescriptionRepository;
import com.caregrid.tenant.TenantContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EhrService {

    private final ConsultationRecordRepository consultationRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public EhrService(ConsultationRecordRepository consultationRecordRepository, PrescriptionRepository prescriptionRepository, AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.consultationRecordRepository = consultationRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    private Long currentTenant() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Missing Tenant Id");
        }
        return tenantId;
    }

    @Transactional
    public ConsultationResponse recordConsultationAndPrescription(CreateConsultationRequest request) {
        Long tenantId = currentTenant();
        Appointment appointment = appointmentRepository.findByIdAndTenantId(Long.valueOf(request.getAppointmentId()), tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment Not Found in this hospital"));

        if (consultationRecordRepository.existsByTenantIdAndAppointmentId(Long.valueOf(request.getAppointmentId()), tenantId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultation Record Already Exists");
        }

        //check if appointment already completed

        if (appointmentRepository.existsByIdAndAppointmentStatus(request.getAppointmentId(), AppointmentStatus.COMPLETED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment Already Completed");
        }


        // Save EHR Consultation Record

        ConsultationRecord consultationRecord = new ConsultationRecord();
        consultationRecord.setTenantId(tenantId);
        consultationRecord.setAppointmentId(Long.valueOf(appointment.getId()));
        consultationRecord.setPatientId(Long.valueOf(appointment.getPatientId()));
        consultationRecord.setDoctorId(Long.valueOf(appointment.getDoctorId()));
        consultationRecord.setBloodPressure(request.getBloodPressure());
        consultationRecord.setTemperatureF(request.getTemperatureF());
        consultationRecord.setPulseRate(request.getPulseRate());
        consultationRecord.setBloodPressure(request.getBloodPressure());
        consultationRecord.setSpo2(request.getSpo2());
        consultationRecord.setWeightKg(request.getWeightKg());
        consultationRecord.setChiefComplaint(request.getChiefComplaint());
        consultationRecord.setDiagnosis(request.getDiagnosis());
        consultationRecord.setClinicalNotes(request.getClinicalNotes());
        consultationRecord.setFollowupDate(request.getFollowUpDate());

        consultationRecord = consultationRecordRepository.save(consultationRecord);

        // create digital Prescription if medicine are prescribed
        Prescription savedRx = null;
        if (request.getMedicines() != null && !request.getMedicines().isEmpty()) {
            Prescription rx = new Prescription();
            rx.setTenantId(tenantId);
            rx.setRxNumber("RX-" + tenantId + "-" + System.currentTimeMillis());
            rx.setConsultationId(consultationRecord.getId());
            rx.setPatientId(Long.valueOf(appointment.getPatientId()));
            rx.setDoctorId(Long.valueOf(appointment.getDoctorId()));
            rx.setGeneralAdvise(request.getGeneralAdvice());

            for (MedicineItemRequest medicineItemRequest : request.getMedicines()) {
                PrescriptionItem rxItem = new PrescriptionItem();
                rxItem.setMedicineName(medicineItemRequest.getMedicineName());
                rxItem.setDosage(medicineItemRequest.getDosage());
                rxItem.setTiming(medicineItemRequest.getTiming());
                rxItem.setDurationDays(medicineItemRequest.getDurationDays());
                rxItem.setInstructions(medicineItemRequest.getInstructions());
                rx.addPrescriptionItem(rxItem);
            }
            savedRx = prescriptionRepository.save(rx);
        }
        appointment.setAppointmentStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        return new ConsultationResponse(consultationRecord, savedRx);
    }


    public List<ConsultationRecord> getPatientMedicalHistory(Long patientId) {
        Long tenantId = currentTenant();
        Patient patient = patientRepository.findByIdAndTenantId(Long.valueOf(patientId), tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient Not Found"));

        return consultationRecordRepository.findAllByTenantIdAndPatientIdOrderByRecordedAtDesc(tenantId, patientId);
    }

    public List<Prescription> getPatientPrescriptionHistory(Long patientId) {
        Long tenantId = currentTenant();
        patientRepository.findByIdAndTenantId(Long.valueOf(patientId), tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient Not Found"));

        return prescriptionRepository.findAllByTenantIdAndPatientIdOrderByIssuedAtDesc(tenantId, patientId);
    }

    public Prescription getPrescriptionById(Long prescriptionId) {
        Long tenantId = currentTenant();
        return prescriptionRepository.findByIdAndTenantId(prescriptionId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescription Not Found"));
    }

    public List<ConsultationRecord> getMyMedicalHistory(Long currentUserId) {
        Long tenantId = currentTenant();

        Patient patient = patientRepository.findByUserIdAndTenantId(currentUserId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient Profile not Found"));


        return consultationRecordRepository.findAllByTenantIdAndPatientIdOrderByRecordedAtDesc(tenantId, patient.getId());
    }

    public List<Prescription> getMyPrescriptionHistory(Long currentUserId) {
        Long tenantId = currentTenant();
        Patient patient = patientRepository.findByUserIdAndTenantId(currentUserId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient Profile not Found"));

        return prescriptionRepository.findAllByTenantIdAndPatientIdOrderByIssuedAtDesc(tenantId, patient.getId());
    }
}

