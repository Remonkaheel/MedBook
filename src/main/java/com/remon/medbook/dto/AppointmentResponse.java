package com.remon.medbook.dto;


import com.remon.medbook.enums.AppointmentStatus;

import java.time.LocalDateTime;


public record AppointmentResponse(

Long id,

Long doctorId,

String doctorName,

Long patientId,

String patientName,

LocalDateTime startTime,

LocalDateTime endTime,

AppointmentStatus status,

LocalDateTime createdAt

) {}