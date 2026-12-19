package com.hospital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.dto.DoctorDetailsDTO;
import com.hospital.dto.RegisterDoctorDTO;
import com.hospital.service.DoctorService;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

	private final DoctorService doctorService;

	public DoctorController(DoctorService doctorService) {
		this.doctorService = doctorService;
	}

	@PostMapping("/register")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
	public ResponseEntity<DoctorDetailsDTO> registerDoctor(@RequestBody RegisterDoctorDTO doctorDTO) {
		DoctorDetailsDTO savedDoctor = doctorService.registerDoctor(doctorDTO);
		return new ResponseEntity<DoctorDetailsDTO>(savedDoctor, HttpStatus.CREATED);
	}

	@PutMapping("/update/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN','DOCTOR')")
	public ResponseEntity<DoctorDetailsDTO> updateDoctorDetails(@PathVariable(name = "id") String doctorId,
			@RequestBody RegisterDoctorDTO doctorDTO) {
		DoctorDetailsDTO updatedDoctor = doctorService.updateDoctorDetails(doctorId, doctorDTO);
		return new ResponseEntity<DoctorDetailsDTO>(updatedDoctor, HttpStatus.OK);
	}

	@GetMapping("/getDoctor/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN','DOCTOR')")
	public ResponseEntity<DoctorDetailsDTO> getDoctorDetails(@PathVariable(name = "id") String doctorId) {
		DoctorDetailsDTO existingDoctor = doctorService.getDoctorDetails(doctorId);
		return new ResponseEntity<DoctorDetailsDTO>(existingDoctor, HttpStatus.OK);
	}

	@GetMapping("/all")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
	public ResponseEntity<List<DoctorDetailsDTO>> getAllDoctors() {
		List<DoctorDetailsDTO> doctorList = doctorService.getAllDoctors();
		return new ResponseEntity<List<DoctorDetailsDTO>>(doctorList, HttpStatus.OK);
	}

	@GetMapping("/search")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN','Doctor')")
	public ResponseEntity<List<DoctorDetailsDTO>> searchDoctorsByName(@RequestParam String name) {
		List<DoctorDetailsDTO> doctors = doctorService.getDoctorsByName(name);
		return ResponseEntity.ok(doctors);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
	public ResponseEntity<Object> deleteDcotor(@PathVariable(name = "id") String doctorId) {

		doctorService.deleteDoctor(doctorId);
		return ResponseEntity.noContent().build();
	}
}
