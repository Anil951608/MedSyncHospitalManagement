package com.hospital.service;

import java.util.List;

import com.hospital.dto.DoctorDetailsDTO;
import com.hospital.dto.RegisterDoctorDTO;

public interface DoctorService {

	DoctorDetailsDTO registerDoctor(RegisterDoctorDTO doctorDTO);

	DoctorDetailsDTO updateDoctorDetails(String doctorId, RegisterDoctorDTO doctorDTO);

	DoctorDetailsDTO getDoctorDetails(String doctorId);

	List<DoctorDetailsDTO> getAllDoctors();

	List<DoctorDetailsDTO> getDoctorsByName(String name);

	void deleteDoctor(String doctorId);

}
