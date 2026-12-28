package com.remon.medbook.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;


public record DoctorCreateRequest(

@NotNull(message = "userId is required")
Long userId,


@NotBlank(message = "Specialty is required")
@Size(max = 255, message = "Specialty must be at most 255 characters")
String specialty,


@Size(max = 2000, message = "Bio must be at most 2000 characters")
String bio,


@NotNull(message = "consultationFee is required")
@DecimalMin(value = "0.01", message = "consultationFee must be at least 0.01")
@Digits(integer = 8, fraction = 2, message = "consultationFee must have at most 8 digits and 2 decimals")
BigDecimal consultationFee

) {}