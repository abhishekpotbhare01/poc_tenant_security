package com.caregrid.repository;

import com.caregrid.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient,Long> {

    List<Patient> findAllByTenantId(Long tenantId);
    Optional<Patient> findByIdAndTenantId(Long id,Long tenantId);

    List<Patient> findByTenantIdAndFullNameContainingIgnoreCase(Long tenantId,String name);



}
