package com.remon.medbook.controller;


import com.remon.medbook.dto.DoctorCreateRequest;

import com.remon.medbook.dto.DoctorResponse;

import com.remon.medbook.service.DoctorService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;


import java.net.URI;

import java.util.List;


@RestController
@RequestMapping("/api/doctors")
public class DoctorController {


private final DoctorService doctorService;


public DoctorController(DoctorService doctorService) {

this.doctorService = doctorService;

}


@PostMapping
public ResponseEntity<DoctorResponse> create(@Valid @RequestBody DoctorCreateRequest request) {
DoctorResponse created = doctorService.create(request);
return ResponseEntity.created(URI.create("/api/doctors/" + created.id())).body(created);

}


@GetMapping("/{id}")
public ResponseEntity<DoctorResponse> getById(@PathVariable Long id) {
return ResponseEntity.ok(doctorService.getById(id));

}


@GetMapping
public ResponseEntity<List<DoctorResponse>> list(@RequestParam(required = false) String specialty) {
return ResponseEntity.ok(doctorService.list(specialty));

}

}