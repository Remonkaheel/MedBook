package com.remon.medbook.dto;


import jakarta.validation.constraints.*;

import java.time.LocalDateTime;


public record AppointmentCreateRequest(

@NotNull(message = "doctorId is required")
Long doctorId,


@NotNull(message = "patientId is required")
Long patientId,


@NotNull(message = "startTime is required")
@Future(message = "startTime must be in the future")
LocalDateTime startTime,


@NotNull(message = "endTime is required")
LocalDateTime endTime

) {}