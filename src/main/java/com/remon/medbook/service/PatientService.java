package com.remon.medbook.service;

import com.remon.medbook.dto.PatientCreateRequest;
import com.remon.medbook.dto.PatientResponse;
import com.remon.medbook.entity.PatientProfile;
import com.remon.medbook.entity.User;
import com.remon.medbook.enums.Role;
import com.remon.medbook.exception.DuplicateProfileException;
import com.remon.medbook.exception.InvalidRequestException;
import com.remon.medbook.exception.NotFoundException;
import com.remon.medbook.mapper.PatientMapper;
import com.remon.medbook.repository.PatientProfileRepository;
import com.remon.medbook.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientService {

    private final PatientProfileRepository patientProfileRepository;
    private final UserRepository userRepository;

    public PatientService(PatientProfileRepository patientProfileRepository, UserRepository userRepository) {
        this.patientProfileRepository = patientProfileRepository;
        this.userRepository = userRepository;
    }

    public PatientResponse create(PatientCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + request.userId()));

        if (user.getRole() != Role.PATIENT) {
            throw new InvalidRequestException("User " + user.getId() + " is not a PATIENT");
        }
        if (patientProfileRepository.existsByUserId(user.getId())) {
            throw new DuplicateProfileException("This user already has a patient profile");
        }

        PatientProfile patient = new PatientProfile();
        patient.setUser(user);
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());

        return PatientMapper.toResponse(patientProfileRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        PatientProfile patient = patientProfileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient profile not found with id: " + id));
        return PatientMapper.toResponse(patient);
    }
}