package com.remon.medbook.dto;


import jakarta.validation.constraints.*;

import java.time.LocalDate;


public record PatientCreateRequest(

@NotNull(message = "userId is required")
Long userId,


@Past(message = "dateOfBirth must be in the past")
LocalDate dateOfBirth,


@Size(max = 20, message = "gender must be at most 20 characters")
String gender

) {}