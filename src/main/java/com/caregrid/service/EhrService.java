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
    public ConsultationResponse recordConsultationAndPrescription(CreateConsultationRequest createConsultationRequest) {
        Long tenantId = currentTenant();
        Appointment appointment = appointmentRepository.findByIdAndTenantId(Long.valueOf(createConsultationRequest.getAppointmentId()), tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment Not Found in this hospital"));

        if (consultationRecordRepository.existsByTenantIdAndAppointmentId(Long.valueOf(createConsultationRequest.getAppointmentId()), tenantId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultation Record Already Exists");
        }

        // Save EHR Consultation Record

        ConsultationRecord consultationRecord = new ConsultationRecord();
        consultationRecord.setTenantId(tenantId);
        consultationRecord.setAppointmentId(Long.valueOf(appointment.getId()));
        consultationRecord.setPatientId(Long.valueOf(appointment.getPatientId()));
        consultationRecord.setDoctorId(Long.valueOf(appointment.getDoctorId()));
        consultationRecord.setBloodPressure(createConsultationRequest.getBloodPressure());
        consultationRecord.setTemperatureF(createConsultationRequest.getTemperatureF());
        consultationRecord.setPulseRate(createConsultationRequest.getPulseRate());
        consultationRecord.setBloodPressure(createConsultationRequest.getBloodPressure());
        consultationRecord.setSpo2(createConsultationRequest.getSpo2());
        consultationRecord.setWeightKg(createConsultationRequest.getWeightKg());
        consultationRecord.setChiefComplaint(createConsultationRequest.getChiefComplaint());
        consultationRecord.setDiagnosis(createConsultationRequest.getDiagnosis());
        consultationRecord.setClinicalNotes(createConsultationRequest.getClinicalNotes());
        consultationRecord.setFollowupDate(createConsultationRequest.getFollowUpDate());

        consultationRecord = consultationRecordRepository.save(consultationRecord);

        // create digital Prescription if medicine are prescribed
        Prescription prescription = null;
        if (createConsultationRequest.getMedicines() != null && !createConsultationRequest.getMedicines().isEmpty()) {
            Prescription rx = new Prescription();
            rx.setTenantId(tenantId);
            rx.setRxNumber("RX-" + tenantId + "-" + System.currentTimeMillis());
            rx.setConsultationId(consultationRecord.getId());
            rx.setPatientId(Long.valueOf(appointment.getPatientId()));
            rx.setDoctorId(Long.valueOf(appointment.getDoctorId()));
            rx.setGeneralAdvise(createConsultationRequest.getGeneralAdvice());

            for (MedicineItemRequest medicineItemRequest : createConsultationRequest.getMedicines()) {
                PrescriptionItem rxItem = new PrescriptionItem();
                rxItem.setMedicineName(medicineItemRequest.getMedicineName());
                rxItem.setDosage(medicineItemRequest.getDosage());
                rxItem.setTiming(medicineItemRequest.getTiming());
                rxItem.setDurationDays(medicineItemRequest.getDurationDays());
                rxItem.setInstructions(medicineItemRequest.getInstructions());
                rx.addPrescriptionItem(rxItem);
            }
            prescription = prescriptionRepository.save(prescription);
        }
        appointment.setAppointmentStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        return new ConsultationResponse(consultationRecord, prescription);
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

        return prescriptionRepository.findByTenantIdAndPatientIdOrderByIssuedAtDesc(tenantId, patientId);
    }

    public Prescription getPrescriptionById(Long prescriptionId) {
        Long tenantId = currentTenant();
        return prescriptionRepository.findByIdAndTenantId(prescriptionId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescription Not Found"));
    }
}

