/**
 * 
 */
package com.remon.medbook.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.remon.medbook.entity.User;
import com.remon.medbook.enums.Role;
import com.remon.medbook.exception.DuplicateEmailException;
import com.remon.medbook.exception.UserNotFoundException;
import com.remon.medbook.repository.UserRepository;

/**
 * 
 */
@Service
@Transactional
public class UserService {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;

		this.passwordEncoder = passwordEncoder;

		}

	
	public User register (String fullname ,String email , String password ,String phone  ) {
		
		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		
		if(userRepository.existsByEmail(normalizedEmail)) {
			throw new DuplicateEmailException("Email is already registered: "+ normalizedEmail);
		}
		
		User user = new User();
		user.setFullName(fullname);
		user.setEmail(normalizedEmail);
		user.setPassword(passwordEncoder.encode(password));
		user.setPhone(phone);
		user.setRole(Role.PATIENT);
		
		return userRepository.save(user); 		
		
	}
	
	@Transactional(readOnly = true)
	public User getByEmail(String email) {
		
	    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
	    
	    return userRepository.findByEmail(normalizedEmail)
	            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + normalizedEmail));
	}
	@Transactional(readOnly = true)
	public User getById(Long id) {
		
		return userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
		
	}
	
}
