package com.remon.medbook.dto;


import java.time.LocalDate;


public record PatientResponse(

Long id,

Long userId,

String fullName,

String email,

LocalDate dateOfBirth,

String gender

) {}