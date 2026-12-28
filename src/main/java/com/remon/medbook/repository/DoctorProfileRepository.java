/**
 * 
 */
package com.remon.medbook.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.remon.medbook.entity.DoctorProfile;

/**
 * 
 */
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
	Optional<DoctorProfile> findByUserId(Long userId);
	
	boolean existsByUserId(Long userId);
	List<DoctorProfile> findBySpecialtyIgnoreCase(String specialty);
}