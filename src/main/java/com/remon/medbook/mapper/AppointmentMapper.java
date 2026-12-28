package com.remon.medbook.mapper;


import com.remon.medbook.dto.AppointmentResponse;

import com.remon.medbook.entity.Appointment;


import java.util.List;


public final class AppointmentMapper {


private AppointmentMapper() {}


public static AppointmentResponse toResponse(Appointment appointment) {

return new AppointmentResponse(

appointment.getId(),

appointment.getDoctor().getId(),

appointment.getDoctor().getUser().getFullName(),

appointment.getPatient().getId(),

appointment.getPatient().getUser().getFullName(),

appointment.getStartTime(),

appointment.getEndTime(),

appointment.getStatus(),

appointment.getCreatedAt()

);

}


public static List<AppointmentResponse> toResponseList(List<Appointment> appointments) {

return appointments.stream().map(AppointmentMapper::toResponse).toList();

}

}