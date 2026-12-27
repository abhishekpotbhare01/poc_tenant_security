package com.caregrid.repository;

import com.caregrid.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findAllByTenantIdAndPatientIdOrderByIssuedAtDesc(Long tenantId, Long patientId);

    Optional<Prescription> findByIdAndTenantId(Long id, Long tenantId);

    Optional<Prescription> findByConsultationIdAndTenantId(Long tenantId, Long patientId);

}
