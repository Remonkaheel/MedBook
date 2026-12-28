package com.remon.medbook.mapper;


import com.remon.medbook.dto.DoctorResponse;

import com.remon.medbook.entity.DoctorProfile;

import com.remon.medbook.entity.User;


import java.util.List;


public final class DoctorMapper {


private DoctorMapper() {}


public static DoctorResponse toResponse(DoctorProfile doctor) {

User user = doctor.getUser();

return new DoctorResponse(

doctor.getId(),

user.getId(),

user.getFullName(),

user.getEmail(),

doctor.getSpecialty(),

doctor.getBio(),

doctor.getConsultationFee()

);

}


public static List<DoctorResponse> toResponseList(List<DoctorProfile> doctors) {

return doctors.stream().map(DoctorMapper::toResponse).toList();

}

}