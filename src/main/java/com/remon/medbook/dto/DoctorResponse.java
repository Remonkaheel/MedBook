package com.remon.medbook.dto;


import java.math.BigDecimal;


public record DoctorResponse(

Long id,

Long userId,

String fullName,

String email,

String specialty,

String bio,

BigDecimal consultationFee

) {}