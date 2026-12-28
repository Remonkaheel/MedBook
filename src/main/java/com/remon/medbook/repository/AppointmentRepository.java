/**
 * 
 */
package com.remon.medbook.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;

import com.remon.medbook.entity.Appointment;
import com.remon.medbook.enums.AppointmentStatus;

/**
 * 
 */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
	List<Appointment> findByDoctorId(Long doctorId);
	
	List<Appointment> findByPatientId(Long patientId);
	
	List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
	
	List<Appointment> findByDoctorIdOrderByStartTimeDesc(Long doctorId);
	List<Appointment> findByPatientIdOrderByStartTimeDesc(Long patientId);
}