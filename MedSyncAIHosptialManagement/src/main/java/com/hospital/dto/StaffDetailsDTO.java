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
public class StaffDetailsDTO {
	
    private String staffId;
    
    private String firstName;
    
    private String lastName;
    
    private String email;
    
    private String phoneNumber;
    
    private AddressDTO addressDTO;
    
    private String role;
    
    private double experienceInYears;
    
    private LocalDate dateOfJoining;
    
    private boolean isActive;
    
    private boolean canLogin;
}

