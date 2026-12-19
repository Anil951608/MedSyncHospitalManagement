package com.hospital.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data

@NoArgsConstructor

@AllArgsConstructor
public class RegistePatientDTO {

	private String firstName;

	private String lastName;

	private String email;

	private String phoneNumber;

	private AddressDTO addressDTO;

	private String gender;

	private LocalDate dateOfBirth; // Stored in 'YYYY-MM-DD' format.
}
