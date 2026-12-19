package com.hospital.service.impl;

import com.hospital.dao.PatientRepository;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.hospital.builder.PatientBuilder;
import com.hospital.dto.PatientDetailsDTO;
import com.hospital.dto.RegistePatientDTO;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.exception.PatientServiceException;
import com.hospital.model.Patient;
import com.hospital.service.PatientService;
import com.hospital.util.Constants;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PatientServiceImpl implements PatientService {

	private final PatientRepository patientRepository;

	PatientServiceImpl(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	@Override
	public PatientDetailsDTO registerPatient(RegistePatientDTO patientDTO) {
		try {
			Patient patient = PatientBuilder.buildPatientFromDTO(patientDTO);
			Patient savedPatient = patientRepository.save(patient);
			log.info(Constants.CREATED,"Patient ",savedPatient.getPatientId());
			return PatientBuilder.buildPatientDetailsDTOFromPatient(savedPatient);
		} catch (Exception e) {
			log.error(Constants.ERROR," saving patient: ",e.getMessage());
			throw new PatientServiceException(Constants.ERROR+" saving patient: "+e.getMessage());
		}
	}

	@Override
	public PatientDetailsDTO updatePatient(String id, RegistePatientDTO patientDTO) {
		try {
			
			Patient existingPatient = patientRepository.findById(id)
					.orElseThrow(()-> new PatientNotFoundException("Patient "+Constants.NOT_FOUND+id));
			log.info(Constants.RETRIEVED,"Patient",id);
			
			Patient updatedPatient = PatientBuilder.buildPatientFromDTO(patientDTO);
			updatedPatient.setPatientId(existingPatient.getPatientId());
			updatedPatient.getAddress().setAddressId(existingPatient.getAddress().getAddressId());
			
			patientRepository.save(updatedPatient);
			log.info(Constants.UPDATED,"Patient ",id);
			
			return PatientBuilder.buildPatientDetailsDTOFromPatient(updatedPatient);
			
		} catch (DataAccessException e) {
			log.error("{} updating patient with ID: {} - Exception: {}", Constants.ERROR, id, e.getMessage());
            throw new PatientServiceException(Constants.ERROR + " updating patient with ID: {} " + id);
		}catch (PatientNotFoundException e) {
			log.warn(e.getMessage());
            throw e;
		}catch (Exception e) {
			log.error("{} updating patient with ID: {} - Exception - {}", Constants.ERROR, id, e);
            throw new PatientServiceException(Constants.ERROR + " updating patient with ID: {} " + id);
		}
	}

	@Override
	public PatientDetailsDTO getPatientById(String id) {
        try {
            Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient " + Constants.NOT_FOUND + id));

            log.info(Constants.RETRIEVED,"Patient ", id);
            return PatientBuilder.buildPatientDetailsDTOFromPatient(patient);
            
        } catch (DataAccessException e) {
            log.error("{} fetching patient details with ID: {} - Exception: {}", Constants.ERROR, id, e.getMessage());
            throw new PatientServiceException(Constants.ERROR + " fetching patient details with ID: " + id);
        } catch (PatientNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} fetching patient details with ID: {} - Exception - {}", Constants.ERROR, id, e);
            throw new PatientServiceException(Constants.ERROR + " fetching patient details with ID: " + id);
        }
    }

	@Override
	public List<PatientDetailsDTO> getAllPatients() {
		try {
			
			List<Patient> allPatients = patientRepository.findAll();
			if (allPatients.isEmpty()) {
				log.info("No Patient Found");
			}
			
			return allPatients.stream()
					.map(PatientBuilder::buildPatientDetailsDTOFromPatient)
					.collect(Collectors.toList());
		} catch (Exception e) {
            log.error("{} Fetching all patient details: {}", Constants.ERROR, e.getMessage());
            throw new PatientServiceException(Constants.ERROR + " Fetching all patient details: " + e.getMessage());
        }
	}

	@Override
	public List<PatientDetailsDTO> getPatientByName(String name) {
		try {
			List<Patient> patientList=patientRepository.findByFirstNameContainingIgnoreCase(name);
			if (patientList.isEmpty()) {
				log.warn("No patients found with name containing: {}", name);
				throw new PatientNotFoundException("No patients found with name: " + name);
			}
			log.info("Retrieved {} patients with name containing: {}", patientList.size(), name);
			
			return patientList.stream()
					.map(PatientBuilder::buildPatientDetailsDTOFromPatient)
					.collect(Collectors.toList());
			
		} catch (PatientNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} retrieving patients with name: {} - exception - {}", Constants.ERROR, name, e);
            throw new PatientServiceException(Constants.ERROR + " retrieving patients with name: " + name);
        }
	}

	@Override
	public PatientDetailsDTO getPatientByPhoneNumber(String phoneNumber) {
		try {
			Patient patient = patientRepository.findByPhoneNumber(phoneNumber)
							.orElseThrow(() -> new PatientNotFoundException("Patient Not Found With Phone Number : " + phoneNumber));
			
			log.info("Patient {} retrieved successfully", patient.getPatientId());
	        return PatientBuilder.buildPatientDetailsDTOFromPatient(patient);
		}catch (DataAccessException e) {
            log.error("{} fetching patient details with Phone Number: {} - Exception: {}", Constants.ERROR, phoneNumber, e.getMessage());
            throw new PatientServiceException(Constants.ERROR + " fetching patient details with Phone Number: " + phoneNumber);
        } 
		catch (PatientNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} fetching patient details with Phone Number: {} - Exception - {}", Constants.ERROR, phoneNumber, e);
            throw new PatientServiceException(Constants.ERROR + " fetching patient details with Phone number: " + phoneNumber);
        }
	}

	@Override
	public void deletePatient(String patientId) {
        try {
            if (!patientRepository.existsById(patientId)) {
                log.warn("Patient {} not found", patientId);
                throw new PatientNotFoundException("Patient " + Constants.NOT_FOUND + patientId);
            }

            patientRepository.deleteById(patientId);
            log.info("Patient {} {}",Constants.DELETED,  patientId);

        } catch (DataAccessException e) {
            log.error("{} deleting patient with ID: {} - Exception: {}", Constants.ERROR, patientId, e.getMessage());
            throw new PatientServiceException(Constants.ERROR + " deleting patient with ID: " + patientId);
        } catch (PatientNotFoundException e) {
            log.warn(e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("{} deleting patient with ID: {} - exception - {}", Constants.ERROR, patientId, e);
            throw new PatientServiceException(Constants.ERROR + " deleting patient with ID: " + patientId);
        }
    }

}
