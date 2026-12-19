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

import com.hospital.dto.PatientDetailsDTO;
import com.hospital.dto.RegistePatientDTO;
import com.hospital.service.PatientService;

@RestController
@RequestMapping("/patient")
public class PatientController {
	private final PatientService patientService;

	public PatientController(PatientService patientService) {
		this.patientService = patientService;
	}

	@PostMapping("/register")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
	public ResponseEntity<PatientDetailsDTO> registerPatient(@RequestBody RegistePatientDTO patientDTO) {
		PatientDetailsDTO savedPatient = patientService.registerPatient(patientDTO);
		return new ResponseEntity<PatientDetailsDTO>(savedPatient, HttpStatus.CREATED);
	}

	@PutMapping("/update/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
	public ResponseEntity<PatientDetailsDTO> updatePatient(@PathVariable String id,
			@RequestBody RegistePatientDTO patientDTO) {
		PatientDetailsDTO updatedPatient = patientService.updatePatient(id, patientDTO);
		return ResponseEntity.ok(updatedPatient);

	}

	@GetMapping("/getPatientById/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN','DOCTOR')")
	public ResponseEntity<PatientDetailsDTO> getPatientById(@PathVariable String id) {
		PatientDetailsDTO patientDetails = patientService.getPatientById(id);
		return ResponseEntity.ok(patientDetails);
	}

	@GetMapping("/getAllPatients")
	@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN','DOCTOR')")
	public ResponseEntity<List<PatientDetailsDTO>> getAllPatients() {
		List<PatientDetailsDTO> patients = patientService.getAllPatients();
		return ResponseEntity.ok(patients);
	}

	@GetMapping("/search")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN','DOCTOR')")
	public ResponseEntity<?> searchPatient(@RequestParam(required = false) String name,
			@RequestParam(required = false) String phoneNumber) {
		if (name != null) {
			List<PatientDetailsDTO> patients = patientService.getPatientByName(name);
			return ResponseEntity.ok(patients);
		} else if (phoneNumber != null) {
			PatientDetailsDTO patient = patientService.getPatientByPhoneNumber(phoneNumber);
			return ResponseEntity.ok(patient);
		} else {
			return ResponseEntity.badRequest().body("Please provide a name or phoneNumber.");
		}
	}

	@DeleteMapping("/{patientId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
	public ResponseEntity<?> deletePatient(@PathVariable String patientId) {
		patientService.deletePatient(patientId);
		return ResponseEntity.noContent().build();
	}

}
