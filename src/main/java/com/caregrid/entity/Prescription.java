package com.caregrid.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prescription")
public class Prescription extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String rxNumber;  //  RX-2-5683683
    @Column(name = "consultation_id",nullable = false,unique = true)
    private Long consultationId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;
    @Column(length = 500)
    private String generalAdvise;
    @Column(nullable = false,updatable = false)
    private LocalDateTime issuedAt=LocalDateTime.now();
    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<PrescriptionItem> prescriptionItems=new ArrayList<>();

    public void addPrescriptionItem(PrescriptionItem item){
        prescriptionItems.add(item);
        item.setPrescription(this);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRxNumber() {
        return rxNumber;
    }

    public void setRxNumber(String rxNumber) {
        this.rxNumber = rxNumber;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public String getGeneralAdvise() {
        return generalAdvise;
    }

    public void setGeneralAdvise(String generalAdvise) {
        this.generalAdvise = generalAdvise;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public List<PrescriptionItem> getPrescriptionItems() {
        return prescriptionItems;
    }

    public void setPrescriptionItems(List<PrescriptionItem> prescriptionItems) {
        this.prescriptionItems = prescriptionItems;
    }
}
