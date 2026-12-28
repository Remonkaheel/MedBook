package com.remon.medbook.controller;

import com.remon.medbook.dto.AppointmentCreateRequest;
import com.remon.medbook.dto.AppointmentResponse;
import com.remon.medbook.exception.InvalidRequestException;
import com.remon.medbook.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentCreateRequest request) {
        AppointmentResponse created = appointmentService.create(request);
        return ResponseEntity.created(URI.create("/api/appointments/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> list(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId) {

        if (doctorId != null && patientId != null) {
            throw new InvalidRequestException("Pass either doctorId or patientId, not both");
        }
        if (doctorId != null) {
            return ResponseEntity.ok(appointmentService.listByDoctor(doctorId));
        }
        if (patientId != null) {
            return ResponseEntity.ok(appointmentService.listByPatient(patientId));
        }
        throw new InvalidRequestException("Pass doctorId or patientId");
    }
}