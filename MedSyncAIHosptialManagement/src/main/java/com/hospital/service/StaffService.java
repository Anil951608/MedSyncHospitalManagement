package com.hospital.service;

import java.util.List;

import com.hospital.dto.RegisterStaffDTO;
import com.hospital.dto.StaffDetailsDTO;

public interface StaffService {

	StaffDetailsDTO registerStaff(RegisterStaffDTO registerStaffDTO);

	StaffDetailsDTO updateStaff(String staffId, RegisterStaffDTO registerStaffDTO);

	StaffDetailsDTO getStaffDetails(String id);

	List<StaffDetailsDTO> getAllStaffDetails();

	List<StaffDetailsDTO> getStaffByName(String name);

	void deleteStaff(String id);

}
