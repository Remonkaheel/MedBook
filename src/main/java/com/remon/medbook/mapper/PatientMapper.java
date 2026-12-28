package com.remon.medbook.mapper;


import com.remon.medbook.dto.PatientResponse;

import com.remon.medbook.entity.PatientProfile;

import com.remon.medbook.entity.User;


import java.util.List;


public final class PatientMapper {


private PatientMapper() {}


public static PatientResponse toResponse(PatientProfile patient) {

User user = patient.getUser();

return new PatientResponse(

patient.getId(),

user.getId(),

user.getFullName(),

user.getEmail(),

patient.getDateOfBirth(),

patient.getGender()

);

}


public static List<PatientResponse> toResponseList(List<PatientProfile> patients) {

return patients.stream().map(PatientMapper::toResponse).toList();

}

}