//package com.remon.medbook.config;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import com.remon.medbook.entity.Appointment;
//import com.remon.medbook.entity.DoctorProfile;
//import com.remon.medbook.entity.PatientProfile;
//import com.remon.medbook.entity.User;
//import com.remon.medbook.enums.AppointmentStatus;
//import com.remon.medbook.enums.Role;
//import com.remon.medbook.repository.AppointmentRepository;
//import com.remon.medbook.repository.DoctorProfileRepository;
//import com.remon.medbook.repository.PatientProfileRepository;
//import com.remon.medbook.service.UserService;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//@Configuration
//public class DevDataRunner {
//
//    @Bean
//    CommandLineRunner runDayTwoSmokeTest(
//            UserService userService,
//            DoctorProfileRepository doctorProfileRepository,
//            PatientProfileRepository patientProfileRepository,
//            AppointmentRepository appointmentRepository
//    ) {
//        return args -> {
//            String docEmail = "dr.ahmed.demo@clinic.test";
//            String patEmail = "sara.demo@clinic.test";
//
//            User doctorUser = userService.register(
//                    "Dr. Ahmed Hassan", docEmail, "secret123", "01000000001", Role.DOCTOR
//            );
//            DoctorProfile doctorProfile = new DoctorProfile();
//            doctorProfile.setUser(doctorUser);
//            doctorProfile.setSpecialty("Cardiology");
//            doctorProfile.setBio("Consultant cardiologist");
//            doctorProfile.setConsultationFee(new BigDecimal("500.00"));
//            doctorProfile = doctorProfileRepository.save(doctorProfile);
//
//            User patientUser = userService.register(
//                    "Sara Ali", patEmail, "secret123", "01000000002", Role.PATIENT
//            );
//            PatientProfile patientProfile = new PatientProfile();
//            patientProfile.setUser(patientUser);
//            patientProfile.setDateOfBirth(LocalDate.of(1998, 5, 12));
//            patientProfile.setGender("Female");
//            patientProfile = patientProfileRepository.save(patientProfile);
//
//            Appointment appointment = new Appointment();
//            appointment.setDoctor(doctorProfile);
//            appointment.setPatient(patientProfile);
//            appointment.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
//            appointment.setEndTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(30));
//            appointment.setStatus(AppointmentStatus.BOOKED);
//            appointment = appointmentRepository.save(appointment);
//
//            User fetchedDoctor = userService.getByEmail("  DR.AHMED.DEMO@CLINIC.TEST ");
//            System.out.println("Fetched user id=" + fetchedDoctor.getId() + ", email=" + fetchedDoctor.getEmail());
//            System.out.println("DoctorProfile id=" + doctorProfile.getId() + ", specialty=" + doctorProfile.getSpecialty());
//            System.out.println("Appointment id=" + appointment.getId()
//                    + ", doctorProfileId=" + appointment.getDoctor().getId()
//                    + ", patientProfileId=" + appointment.getPatient().getId()
//                    + ", status=" + appointment.getStatus());
//        };
//    }
//}