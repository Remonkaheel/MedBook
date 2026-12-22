/**
 * 
 */
package com.remon.medbook.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.remon.medbook.enums.Role;

import jakarta.persistence.*;
import lombok.*;

/**
 * 
 */
@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String fullName;
	
	@Column(nullable = false , unique = true)
	private String email;
	
	@Column(nullable = false)
	private String password;
	
	private String phone;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Role role;
	
	@Column(nullable = false)
	private boolean emailVerified = false;
	
	@CreationTimestamp
	@Column(nullable = false , updatable = false)
	private LocalDateTime createdAt;
	
}
