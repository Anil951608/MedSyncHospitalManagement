package com.hospital.service;

import java.util.List;

import com.hospital.dto.PatientDetailsDTO;
import com.hospital.dto.RegistePatientDTO;

public interface PatientService {

	PatientDetailsDTO registerPatient(RegistePatientDTO patientDTO);

	PatientDetailsDTO updatePatient(String id, RegistePatientDTO patientDTO);

	PatientDetailsDTO getPatientById(String id);

	List<PatientDetailsDTO> getAllPatients();

	List<PatientDetailsDTO> getPatientByName(String name);

	PatientDetailsDTO getPatientByPhoneNumber(String phoneNumber);

	void deletePatient(String patientId);

}
