package com.hospital.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.dao.DoctorRepository;
import com.hospital.dao.DoctorScheduleRepository;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.DoctorStatusUpdateFailedException;
import com.hospital.exception.InvalidDateException;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorSchedule;
import com.hospital.service.DoctorScheduleService;
import com.hospital.util.Constants;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DoctorScheduleServiceImpl implements DoctorScheduleService {

	private final DoctorScheduleRepository doctorScheduleRepository;
	private final DoctorRepository doctorRepository;

	DoctorScheduleServiceImpl(DoctorRepository doctorRepository, DoctorScheduleRepository doctorScheduleRepository) {
		this.doctorRepository = doctorRepository;
		this.doctorScheduleRepository = doctorScheduleRepository;
	}


	@Override
	@Transactional
	public void markDoctorUnavilable(String doctorId, List<LocalDate> dates) {
		try {
			log.info("Marking doctor with ID {} as unavailable for dates: {}", doctorId, dates);
			
			validateDates(dates);
			Doctor existingDoctor = doctorRepository.findById(doctorId)
					.orElseThrow(()-> new DoctorNotFoundException("Doctor " + Constants.NOT_FOUND + doctorId));
			
			// Fetch existing unavailable dates
			List<LocalDate> existindDoctorUnavailDates=doctorScheduleRepository
					.findUnavailableDatesByDoctorId(doctorId);
			
			// Filter out already unavailable dates -> remaining new dates 
			List<LocalDate> newDates = dates.stream()
					.filter(date->!existindDoctorUnavailDates.contains(date))
					.collect(Collectors.toList());
			
			 if (newDates.isEmpty()) {
		            log.warn("No new unavailable dates to update for doctor {}", doctorId);
		            throw new DoctorStatusUpdateFailedException("No new unavailable dates to update for doctor : " + doctorId);
		     }
			 
			 List<DoctorSchedule> unAvailableDates = newDates.stream()
					 .map(date->new DoctorSchedule(null, existingDoctor, date))
					 .collect(Collectors.toList());
			 
			 doctorScheduleRepository.saveAll(unAvailableDates);
			 log.info("Successfully marked doctor {} as unavailable for new dates: {}", doctorId, newDates);
	    } catch (DoctorNotFoundException e) {
	        log.error("Doctor " + Constants.NOT_FOUND + " {} - Exception - {}", doctorId, e.getMessage());
	        throw e;
	    }catch(InvalidDateException e) {
        	log.error(e.getMessage());
        	throw e;
        } 
	    catch(DoctorStatusUpdateFailedException e) {
	    	throw e;
	    }
	    catch (Exception e) {
	    	log.error(Constants.ERROR +" marking doctor {} as unavailable", doctorId, e);
	        throw new DoctorStatusUpdateFailedException(Constants.ERROR + " marking doctor as unavailable - Exception - " + e.getMessage());
	    }
	}
	
	
	@Override
	@Transactional
	public void removeUnavailableDates(String doctorId, List<LocalDate> dates) {
        try {
            log.info("Removing unavailable dates for doctor with ID {}: {}", doctorId, dates);
            
            validateDates(dates);

            if (!doctorRepository.existsById(doctorId)) {
                throw new DoctorNotFoundException("Doctor not found with ID: " + doctorId);
            }

            doctorScheduleRepository.deleteByDoctor_StaffIdAndUnAvailableDateIn(doctorId, dates);

            log.info("Successfully removed unavailable dates for doctor {}", doctorId);
        } catch (DoctorNotFoundException e) {
            log.error("Doctor " + Constants.NOT_FOUND + " {} - Exception - {}", doctorId, e.getMessage());
            throw e;
        } catch(InvalidDateException e) {
        	log.error(e.getMessage());
        	throw e;
        }
        catch (Exception e) {
	        log.error(Constants.ERROR +" marking doctor {} as unavailable", doctorId, e);
	        throw new DoctorStatusUpdateFailedException(Constants.ERROR + " marking doctor as unavailable - Exception - " + e.getMessage());
	    }
    }


	@Override
	public boolean isDoctorAvailable(String doctorId, LocalDate date) {
        try {
            log.info("Checking availability for doctor ID {} on {}", doctorId, date);
            
            validateDate(date);

            if (!doctorRepository.existsById(doctorId)) {
                throw new DoctorNotFoundException("Doctor not found with ID: " + doctorId);
            }

            boolean available = !doctorScheduleRepository.existsByDoctor_StaffIdAndUnAvailableDate(doctorId, date);

            log.info("Doctor {} is {} on {}", doctorId, available ? "AVAILABLE" : "UNAVAILABLE", date);
            return available;
        } catch (DoctorNotFoundException e) {
            log.error("Doctor " + Constants.NOT_FOUND + " {} - Exception - {}", doctorId, e.getMessage());
            throw e;
        }catch(InvalidDateException e) {
        	log.error(e.getMessage());
        	throw e;
        }
        catch (Exception e) {
	        log.error(Constants.ERROR +" fetching doctor {} availability {}", doctorId, e);
	        throw new DoctorStatusUpdateFailedException(Constants.ERROR + " fetching doctor availability - Exception - " + e.getMessage());
	    }
    }
	
	
	private void validateDates(List<LocalDate> dates) {

		LocalDate today = LocalDate.now();
		if (dates.stream().anyMatch(match->match.isBefore(today))) {
			throw new InvalidDateException("Dates must be today or later.");
		}
	}
	
	private void validateDate(LocalDate date) {
		LocalDate today = LocalDate.now();
		if (date.isBefore(today)) {
			throw new InvalidDateException("Date must be today or later.");
		}
	}

}
