package com.caregrid.service;

import com.caregrid.dto.AppointmentRequest;
import com.caregrid.entity.Appointment;
import com.caregrid.entity.AppointmentStatus;
import com.caregrid.entity.Role;
import com.caregrid.repository.AppointmentRepository;
import com.caregrid.repository.PatientRepository;
import com.caregrid.repository.UserRepository;
import com.caregrid.tenant.TenantContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    private Long currentTenantId(){
        Long tenantId = TenantContext.getTenantId();
        if(tenantId == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing Tenant Id");
        }
        return tenantId;
    }

    @Transactional
    public Appointment createAppointment(AppointmentRequest request){
        Long   tenantId = currentTenantId();
        patientRepository.findByIdAndTenantId(request.getPatientId(),tenantId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Patient Not Found"));

        // validate if doctor exists or not
        userRepository.findByIdAndTenantIdAndRole(request.getDoctorId(),tenantId, Role.DOCTOR)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Doctor Not Found"));

        Appointment appointment = new Appointment();
        appointment.setTenantId(tenantId);
        appointment.setPatientId(request.getPatientId());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setAppointmentStatus(AppointmentStatus.SCHEDULED);

        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments(){
        return appointmentRepository.findAllByTenantIdOrderByAppointmentTimeDesc(currentTenantId());
    }

    public Appointment getAppointmentById(Long id){
        return  appointmentRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Appointment Not Found"));

    }
    public List<Appointment> getAllAppointmentByDoctorId(Long doctorId){
        return appointmentRepository.findAllByTenantIdAndDoctorIdOrderByAppointmentTimeDesc(currentTenantId(),doctorId);
    }

    public List<Appointment> getAllAppointmentByPatientId(Long patientId){
        return appointmentRepository.findAllByTenantIdAndPatientIdOrderByAppointmentTimeDesc(currentTenantId(),patientId);
    }

    @Transactional
    public Appointment updateAppointment(Long id, AppointmentStatus requestStatus){

        Appointment appointment = getAppointmentById(id);
        appointment.setAppointmentStatus(requestStatus);
        return appointmentRepository.save(appointment);
    }
}
