package com.caregrid.repository;

import com.caregrid.entity.Appointment;
import com.caregrid.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment,Long> {

    List<Appointment> findAllByTenantId(Long tenantId);

    Optional<Appointment> findByIdAndTenantId(Long id,Long tenantId);

    List<Appointment> findAllByTenantIdOrderByAppointmentTimeDesc(Long tenantId);
    List<Appointment> findAllByTenantIdAndDoctorIdOrderByAppointmentTimeDesc(Long tenantId,Long doctorId);

    List<Appointment> findAllByTenantIdAndPatientIdOrderByAppointmentTimeDesc(Long tenantId,Long patientId);
    List<Appointment> findAllByTenantIdAndAppointmentStatus(Long tenantId, AppointmentStatus appointmentStatus);

    boolean existsByIdAndAppointmentStatus(Long id,AppointmentStatus appointmentStatus);
}
