package com.remon.medbook.service;


import com.remon.medbook.dto.DoctorCreateRequest;

import com.remon.medbook.dto.DoctorResponse;

import com.remon.medbook.entity.DoctorProfile;

import com.remon.medbook.entity.User;

import com.remon.medbook.enums.Role;

import com.remon.medbook.exception.DuplicateProfileException;

import com.remon.medbook.exception.InvalidRequestException;

import com.remon.medbook.exception.NotFoundException;

import com.remon.medbook.mapper.DoctorMapper;

import com.remon.medbook.repository.DoctorProfileRepository;

import com.remon.medbook.repository.UserRepository;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;


import java.util.List;


@Service
@Transactional
public class DoctorService {


private final DoctorProfileRepository doctorProfileRepository;

private final UserRepository userRepository;


public DoctorService(DoctorProfileRepository doctorProfileRepository, UserRepository userRepository) {
	
this.doctorProfileRepository = doctorProfileRepository;
this.userRepository = userRepository;

}


public DoctorResponse create(DoctorCreateRequest request) {

User user = userRepository.findById(request.userId())
	.orElseThrow(() -> new NotFoundException("User not found with id: " + request.userId()));

if (user.getRole() != Role.DOCTOR) {
	throw new InvalidRequestException("User " + user.getId() + " is not a DOCTOR");

}

if (doctorProfileRepository.existsByUserId(user.getId())) {
	throw new DuplicateProfileException("This user already has a doctor profile");

}


DoctorProfile doctor = new DoctorProfile();
doctor.setUser(user);
doctor.setSpecialty(request.specialty().trim());
doctor.setBio(request.bio());
doctor.setConsultationFee(request.consultationFee());

return DoctorMapper.toResponse(doctorProfileRepository.save(doctor));

}

@Transactional(readOnly = true)
public DoctorResponse getById(Long id) {

DoctorProfile doctor = doctorProfileRepository.findById(id)
	.orElseThrow(() -> new NotFoundException("Doctor profile not found with id: " + id));
return DoctorMapper.toResponse(doctor);

}


@Transactional(readOnly = true)
public List<DoctorResponse> list(String specialty) {

List<DoctorProfile> doctors = (specialty == null || specialty.isBlank())
? doctorProfileRepository.findAll()
: doctorProfileRepository.findBySpecialtyIgnoreCase(specialty.trim());

return DoctorMapper.toResponseList(doctors);

}

}