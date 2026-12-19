package com.hospital.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.hospital.builder.DoctorBuilder;
import com.hospital.dao.DoctorRepository;
import com.hospital.dto.DoctorDetailsDTO;
import com.hospital.dto.RegisterDoctorDTO;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.DoctorServiceException;
import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;
import com.hospital.util.Constants;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DoctorServiceImpl implements DoctorService {

	private final DoctorRepository doctorRepository;

	DoctorServiceImpl(DoctorRepository doctorRepository) {
		this.doctorRepository = doctorRepository;
	}

	@Override
	public DoctorDetailsDTO registerDoctor(RegisterDoctorDTO doctorDTO) {
        try {
            Doctor doctor = DoctorBuilder.buildDoctorFromDTO(doctorDTO);
            Doctor savedDoctor = doctorRepository.save(doctor);
            log.info("Doctor " + Constants.CREATED, savedDoctor.getStaffId());
            return DoctorBuilder.buildDoctorDetailsDTOFromDoctor(savedDoctor);
        } catch (Exception e) {
            log.error(Constants.ERROR+ " saving doctor: {}", e.getMessage());
            throw new DoctorServiceException(Constants.ERROR+ " saving doctor" + e.getMessage());
        }
    }

	@Override
	public DoctorDetailsDTO updateDoctorDetails(String doctorId, RegisterDoctorDTO doctorDTO) {
        try {
            Doctor existingDoctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor " + Constants.NOT_FOUND + doctorId));
            
            log.info(Constants.RETRIEVED, "Doctor" ,  doctorId);

            Doctor updatedDoctor = DoctorBuilder.buildDoctorFromDTO(doctorDTO);

            // Preserve essential details from the existing doctor
            updatedDoctor.getUser().setUserId(existingDoctor.getUser().getUserId());
            updatedDoctor.getUser().setPassword(existingDoctor.getUser().getPassword());
            updatedDoctor.setStaffId(existingDoctor.getStaffId());
            updatedDoctor.getAddress().setAddressId(existingDoctor.getAddress().getAddressId());

            doctorRepository.save(updatedDoctor);
            log.info("Doctor " + Constants.UPDATED + "{}", doctorId);

            return DoctorBuilder.buildDoctorDetailsDTOFromDoctor(updatedDoctor);

        } catch (DataAccessException e) {  // Catching database-related issues
            log.error("{} updating doctor with ID: {} - Exception: {}", Constants.ERROR, doctorId, e.getMessage());
            throw new DoctorServiceException("Database "+ Constants.ERROR + " updating doctor with ID: " + doctorId);
        } catch (DoctorNotFoundException e) {
        	log.error(e.getMessage());// Letting not found exceptions pass through
            throw e;
        } catch (Exception e) { // Catching unexpected errors
            log.error("{} updating doctor with ID: {} - Exception - {}", Constants.ERROR, doctorId, e);
            throw new DoctorServiceException(Constants.ERROR + " updating doctor with ID: " + doctorId);
        }
    }

	@Override
	public DoctorDetailsDTO getDoctorDetails(String doctorId) {
        try {
            Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor" + Constants.NOT_FOUND+ doctorId));

            log.info(Constants.RETRIEVED, "Doctor" ,  doctorId);
            return DoctorBuilder.buildDoctorDetailsDTOFromDoctor(doctor);
            
        } catch (DataAccessException e) {  // Catching database-related issues
            log.error("{} Error updating doctor with ID: {} - Exception: {}", Constants.ERROR, doctorId, e.getMessage(), e);
            throw new DoctorServiceException(Constants.ERROR + " Database error while updating doctor with ID: " + doctorId);
        } 
        catch (DoctorNotFoundException e) {  // Letting this exception pass through
            log.info(e.getMessage());
        	throw e;
        } catch (Exception e) { // Catching unexpected exceptions
            log.error("{} fetching Doctor details with id: {} - Exception - {}", Constants.ERROR, doctorId, e);
            throw new DoctorServiceException(Constants.ERROR + " Unexpected error while fetching Doctor details with id: " + doctorId);
        }
    }

	@Override
	public List<DoctorDetailsDTO> getAllDoctors() {
        try {
            List<Doctor> doctors = doctorRepository.findAll();
            if (doctors.isEmpty()) {
                log.info("No doctors found");
            }
            return doctors.stream()
                    .map(DoctorBuilder::buildDoctorDetailsDTOFromDoctor)
                    .collect(Collectors.toList());
        } catch (Exception e) {
        	log.error(Constants.ERROR+ " Fetching All doctors deatails: {}", e.getMessage());
            throw new DoctorServiceException(Constants.ERROR+ " Fetching All doctors deatails: " + e.getMessage());
        }
    }

	@Override
	public List<DoctorDetailsDTO> getDoctorsByName(String name) {
        try {
            List<Doctor> doctors = doctorRepository.findByFirstNameContainingIgnoreCase(name);
            if (doctors.isEmpty()) {
                log.warn("No doctors found with name containing: {}", name);
                throw new DoctorNotFoundException("No doctors found with name: " + name);
            }

            log.info("Retrieved {} doctors with name containing: {}", doctors.size(), name);
            return doctors.stream()
                          .map(DoctorBuilder::buildDoctorDetailsDTOFromDoctor)
                          .collect(Collectors.toList());

        } catch (DoctorNotFoundException e) {  // Handle specific exception
            log.warn("{}", e.getMessage());
            throw e; 

        } catch (Exception e) {  // Handle other exceptions
            log.error("{} retrieving doctors with name: {} - exception - {}", Constants.ERROR, name, e);
            throw new DoctorServiceException(Constants.ERROR + " retrieving doctors with name: " + name);
        }
    }

	@Override
	public void deleteDoctor(String doctorId) {
        try {
       	 Doctor doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new DoctorNotFoundException("Doctor" + Constants.NOT_FOUND+ doctorId));
       	 doctor.setIsEmployeeActive(false);
       	 doctor.setCanLogin(false);
       	 doctorRepository.save(doctor);
           log.info("Doctor deleted successfully with ID: {}", doctorId);

       } catch (DataAccessException e) { // Handling database-related exceptions
           log.error("{} doctor with ID: {} - Exception: {}", Constants.ERROR, doctorId, e.getMessage());
           throw new DoctorServiceException(Constants.ERROR + " deleting doctor with ID: " + doctorId);
       }
       catch (DoctorNotFoundException e) {  // Letting this exception pass through
           log.info(e.getMessage());
       	throw e;
       } 
       catch (Exception e) { // Catching unexpected errors
           log.error("{} deleting doctor with ID: {} - exception - {}", Constants.ERROR, doctorId, e);
           throw new DoctorServiceException(Constants.ERROR + " deleting doctor with ID: " + doctorId);
       }
   }

}
