package com.remon.medbook.dto;

import com.remon.medbook.enums.Role;

public record UserResponse(
		
		Long id,
		String fullName,
		String email,
		Role role
		
		)
{}
