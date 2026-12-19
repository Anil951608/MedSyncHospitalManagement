package com.hospital.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterStaffDTO {
	
	private String firstName;
	
	private String lastName;
	
	private String phoneNumber;
	
	private String email;
	
	private String role; // Example: "Receptionist", "Technician", etc.
	
	private LocalDate dateOfJoining;
	
	private double experienceInYears;
	
	private boolean canLogin;
	
	private AddressDTO addressDTO; // Address details
}
