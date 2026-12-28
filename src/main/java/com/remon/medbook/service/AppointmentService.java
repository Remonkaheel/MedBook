package com.remon.medbook.service;

import com.remon.medbook.dto.AppointmentCreateRequest;
import com.remon.medbook.dto.AppointmentResponse;
import com.remon.medbook.entity.Appointment;
import com.remon.medbook.entity.DoctorProfile;
import com.remon.medbook.entity.PatientProfile;
import com.remon.medbook.enums.AppointmentStatus;
import com.remon.medbook.exception.InvalidRequestException;
import com.remon.medbook.exception.NotFoundException;
import com.remon.medbook.mapper.AppointmentMapper;
import com.remon.medbook.repository.AppointmentRepository;
import com.remon.medbook.repository.DoctorProfileRepository;
import com.remon.medbook.repository.PatientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorProfileRepository doctorProfileRepository,
                              PatientProfileRepository patientProfileRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
    }

    public AppointmentResponse create(AppointmentCreateRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new InvalidRequestException("endTime must be after startTime");
        }

        DoctorProfile doctor = doctorProfileRepository.findById(request.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor profile not found with id: " + request.doctorId()));
        PatientProfile patient = patientProfileRepository.findById(request.patientId())
                .orElseThrow(() -> new NotFoundException("Patient profile not found with id: " + request.patientId()));

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setStatus(AppointmentStatus.BOOKED);

        return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found with id: " + id));
        return AppointmentMapper.toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listByDoctor(Long doctorId) {
        return AppointmentMapper.toResponseList(appointmentRepository.findByDoctorIdOrderByStartTimeDesc(doctorId));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listByPatient(Long patientId) {
        return AppointmentMapper.toResponseList(appointmentRepository.findByPatientIdOrderByStartTimeDesc(patientId));
    }
}