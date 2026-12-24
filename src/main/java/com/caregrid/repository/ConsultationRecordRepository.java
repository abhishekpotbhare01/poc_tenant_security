package com.caregrid.repository;

import com.caregrid.entity.ConsultationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationRecordRepository extends JpaRepository<ConsultationRecord, Long> {

    List<ConsultationRecord> findAllByTenantIdAndPatientIdOrderByRecordedAtDesc(Long tenantId, Long patientId);

    Optional<ConsultationRecord> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByTenantIdAndAppointmentId(Long tenantId, Long appointmentId);
}
