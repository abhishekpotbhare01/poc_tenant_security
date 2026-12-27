package com.caregrid.repository;

import com.caregrid.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    Optional<Patient> findByIdAndTenantId(Long id, Long tenantId);

    List<Patient> findAllByTenantIdAndFirstNameContainingIgnoreCaseOrTenantIdAndLastNameContainingIgnoreCase(Long tenantId1, String fistName, Long tenantId2, String lastName);

    boolean existsByTenantIdAndPhone(Long tenantId, String phone);

    Optional<Patient> findByUserIdAndTenantId(Long userId, Long tenantId);
}
