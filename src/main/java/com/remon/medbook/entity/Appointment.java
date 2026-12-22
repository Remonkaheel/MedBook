/**
 * 
 */
package com.remon.medbook.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.remon.medbook.enums.AppointmentStatus;
import com.remon.medbook.enums.Role;

import jakarta.persistence.*;
import lombok.*;

/**
 * 
 */
@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY , optional = false)
	@JoinColumn(name = "doctor_id" , nullable = false )
	private DoctorProfile doctor;
	
	@ManyToOne(fetch = FetchType.LAZY , optional = false)
	@JoinColumn(name = "patient_id" , nullable = false )
	private PatientProfile patient;
	
	@Column(nullable = false)
	private LocalDateTime startTime;
	
	@Column(nullable = false)
	private LocalDateTime endTime;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AppointmentStatus status = AppointmentStatus.BOOKED ;
	
	@CreationTimestamp
	@Column(nullable = false , updatable = false)
	private LocalDateTime createdAt;
	
	
}
