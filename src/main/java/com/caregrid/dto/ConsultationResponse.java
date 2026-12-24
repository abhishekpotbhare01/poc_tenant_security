package com.caregrid.dto;

import com.caregrid.entity.ConsultationRecord;
import com.caregrid.entity.Prescription;

public class ConsultationResponse {

    private ConsultationRecord consultationRecord;
    private Prescription prescription;

    public ConsultationResponse(ConsultationRecord consultationRecord, Prescription prescription) {
        this.consultationRecord = consultationRecord;
        this.prescription = prescription;
    }

    public ConsultationRecord getConsultationRecord() {
        return consultationRecord;
    }

    public void setConsultationRecord(ConsultationRecord consultationRecord) {
        this.consultationRecord = consultationRecord;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
    }
}
