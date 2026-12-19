package com.hospital.builder;

import com.hospital.dto.AddressDTO;
import com.hospital.dto.PatientDetailsDTO;
import com.hospital.dto.RegistePatientDTO;
import com.hospital.model.Address;
import com.hospital.model.Patient;

public class PatientBuilder {
	
	public static Patient buildPatientFromDTO(RegistePatientDTO dto) {
		if (dto==null) {
			return null;
		}
		return Patient.builder()
				.firstName(dto.getFirstName())
				.lastName(dto.getLastName())
				.email(dto.getEmail())
				.phoneNumber(dto.getPhoneNumber())
				.gender(dto.getGender())
				.dateOfBirth(dto.getDateOfBirth())
				.address(
						Address.builder()
						.street(dto.getAddressDTO().getStreet())
						.landMark(dto.getAddressDTO().getLandMark())
						.city(dto.getAddressDTO().getCity())
						.state(dto.getAddressDTO().getState())
						.postalCode(dto.getAddressDTO().getPostalCode())
						.country(dto.getAddressDTO().getCountry())
						.build()
						)
				.build();
	}
	
	public static PatientDetailsDTO buildPatientDetailsDTOFromPatient(Patient patient) {
		if (patient==null) {
			return null;
		}
		return PatientDetailsDTO.builder()
				.patientId(patient.getPatientId())
				.firstName(patient.getFirstName())
				.lastName(patient.getLastName())
				.email(patient.getEmail())
				.phoneNumber(patient.getPhoneNumber())
				.gender(patient.getGender())
				.dateOfBirth(patient.getDateOfBirth())
				.addressDTO(
						AddressDTO.builder()
						.street(patient.getAddress().getStreet())
                        .landMark(patient.getAddress().getLandMark())
                        .city(patient.getAddress().getCity())
                        .state(patient.getAddress().getState())
                        .postalCode(patient.getAddress().getPostalCode())
                        .country(patient.getAddress().getCountry())
						.build()
						)
				.build();
	}

}
