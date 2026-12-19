package com.hospital.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hospital.builder.StaffBuilder;
import com.hospital.dao.StaffRepository;
import com.hospital.dto.RegisterStaffDTO;
import com.hospital.dto.StaffDetailsDTO;
import com.hospital.exception.StaffNotFoundException;
import com.hospital.exception.StaffServiceException;
import com.hospital.model.Address;
import com.hospital.model.Staff;
import com.hospital.model.User;
import com.hospital.service.StaffService;
import com.hospital.util.Constants;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class StaffServiceImpl implements StaffService {

	private final PasswordEncoder passwordEncoder;
	private final StaffRepository staffRepository;

	StaffServiceImpl(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
		this.staffRepository = staffRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public StaffDetailsDTO registerStaff(RegisterStaffDTO registerStaffDTO) {
		try {
			Staff staff = StaffBuilder.buildStaffFromDTO(registerStaffDTO);
			Staff savedStaff = staffRepository.save(staff);
			log.info(Constants.CREATED, "Staff ",savedStaff.getStaffId());
			
			return StaffBuilder.buildStaffDetailsDTOFromStaff(savedStaff);
			
		} catch (Exception e) {
			log.error("{} saving staff: {}", Constants.ERROR, e.getMessage());
            throw new StaffServiceException(Constants.ERROR + " saving staff: " + e.getMessage());
		}
	}

	@Override
	public StaffDetailsDTO updateStaff(String staffId, RegisterStaffDTO registerStaffDTO) {
		try {
			Staff existingStaff = staffRepository.findById(staffId).orElseThrow(()-> new StaffNotFoundException("Staff " + Constants.NOT_FOUND + staffId));
			log.info(Constants.RETRIEVED, "Staff", staffId);
			
			Staff updatedStaff = StaffBuilder.buildStaffFromDTO(registerStaffDTO);
			
			  // Preserve essential details from existing staff
            updatedStaff.getUser().setUserId(existingStaff.getUser().getUserId());
            updatedStaff.getUser().setPassword(existingStaff.getUser().getPassword());
            updatedStaff.setStaffId(existingStaff.getStaffId());
            updatedStaff.getAddress().setAddressId(existingStaff.getAddress().getAddressId());
			
			staffRepository.save(updatedStaff);
			log.info("Staff " + Constants.UPDATED, staffId);
			return StaffBuilder.buildStaffDetailsDTOFromStaff(updatedStaff);
			
		} catch (DataAccessException e) {
            log.error("{} updating staff with ID: {} - Exception: {}", Constants.ERROR, staffId, e.getMessage());
            throw new StaffServiceException(Constants.ERROR + " updating staff with ID: " + staffId);
        } catch (StaffNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} updating staff with ID: {} - Exception - {}", Constants.ERROR, staffId, e);
            throw new StaffServiceException(Constants.ERROR + " updating staff with ID: " + staffId);
        }
	}

	@Override
	public StaffDetailsDTO getStaffDetails(String id) {
        try {
            Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new StaffNotFoundException("Staff " + Constants.NOT_FOUND + id));

            log.info(Constants.RETRIEVED, "Staff", id);
            return StaffBuilder.buildStaffDetailsDTOFromStaff(staff);
            
        } catch (DataAccessException e) {
            log.error("{} fetching staff details with ID: {} - Exception: {}", Constants.ERROR, id, e.getMessage());
            throw new StaffServiceException(Constants.ERROR + " fetching staff details with ID: " + id);
        } catch (StaffNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} fetching staff details with ID: {} - Exception - {}", Constants.ERROR, id, e);
            throw new StaffServiceException(Constants.ERROR + " fetching staff details with ID: " + id);
        }
    }

	@Override
	public List<StaffDetailsDTO> getAllStaffDetails() {
		try {
			List<Staff> staffList = staffRepository.findAll();
			if (staffList.isEmpty()) {
				log.info("No staff members found");
			}
			return staffList.stream()
					.map(StaffBuilder::buildStaffDetailsDTOFromStaff)
					.collect(Collectors.toList());
			
		} catch (Exception e) {
			 log.error("{} Fetching all staff details: {}", Constants.ERROR, e.getMessage());
	         throw new StaffServiceException(Constants.ERROR + " Fetching all staff details: " + e.getMessage());
		}
	}

	@Override
	public List<StaffDetailsDTO> getStaffByName(String name) {
        try {
            List<Staff> staffList = staffRepository.findByFirstNameContainingIgnoreCase(name);
            if (staffList.isEmpty()) {
                log.warn("No staff found with name containing: {}", name);
                throw new StaffNotFoundException("No staff found with name: " + name);
            }

            log.info("Retrieved {} staff members with name containing: {}", staffList.size(), name);
            return staffList.stream()
                          .map(StaffBuilder::buildStaffDetailsDTOFromStaff)
                          .collect(Collectors.toList());

        } catch (StaffNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} retrieving staff with name: {} - exception - {}", Constants.ERROR, name, e);
            throw new StaffServiceException(Constants.ERROR + " retrieving staff with name: " + name);
        }
    }

	@Override
	public void deleteStaff(String id) {
        try {
            if (!staffRepository.existsById(id)) {
                log.warn("Staff {} not found", id);
                throw new StaffNotFoundException("Staff " + Constants.NOT_FOUND + id);
            }

            staffRepository.deleteById(id);
            log.info("Staff deleted successfully with ID: {}", id);

        } catch (DataAccessException e) {
            log.error("{} deleting staff with ID: {} - Exception: {}", Constants.ERROR, id, e.getMessage());
            throw new StaffServiceException(Constants.ERROR + " deleting staff with ID: " + id);
        } catch (StaffNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} deleting staff with ID: {} - exception - {}", Constants.ERROR, id, e);
            throw new StaffServiceException(Constants.ERROR + " deleting staff with ID: " + id);
        }
    }
	
	
	
	 @PostConstruct
	 public void preloadAdminStaff() {
	        // Check if admin staff already exists by email
	        String adminEmail = "admin@hospital.com";
	        if (staffRepository.findByUserEmail(adminEmail).isEmpty()) {
	            // Create User
	            User adminUser = new User();
	            adminUser.setEmail(adminEmail);
	            adminUser.setPassword(passwordEncoder.encode("admin123"));
	            adminUser.setRole("ROLE_SUPERADMIN");
	            // Create Address (dummy address)
	            Address adminAddress = new Address();
	            adminAddress.setCity("Admin City");
	            adminAddress.setState("Admin State");
	            adminAddress.setCountry("Admin Country");
	            adminAddress.setPostalCode("000000");
	            adminAddress.setStreet("Admin Street");
	            adminAddress.setLandMark("Admin LandMark");

	            // Create Staff
	            Staff adminStaff = new Staff();
	            adminStaff.setFirstName("Admin");
	            adminStaff.setLastName("Staff");
	            adminStaff.setPhoneNumber("1234567890");
	            adminStaff.setAddress(adminAddress);
	            adminStaff.setDateOfJoining(LocalDate.now());
	            adminStaff.setExperienceInYears(00.0);
	            adminStaff.setIsEmployeeActive(true);
	            adminStaff.setCanLogin(true);
	            adminStaff.setUser(adminUser);

	            staffRepository.save(adminStaff);
	            log.info("Admin staff created successfully!");
	        } else {
	        	log.warn("Admin staff already exists.");
	        }
	    }

}
