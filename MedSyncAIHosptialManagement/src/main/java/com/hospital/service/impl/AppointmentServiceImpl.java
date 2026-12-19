package com.hospital.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.builder.AppointmentBuilder;
import com.hospital.dao.AppointmentRepository;
import com.hospital.dao.DoctorRepository;
import com.hospital.dao.DoctorScheduleRepository;
import com.hospital.dao.PatientRepository;
import com.hospital.dto.AppointmentDTO;
import com.hospital.dto.RescheduleAppointmentDTO;
import com.hospital.exception.AppointmentAlreadyExistsException;
import com.hospital.exception.AppointmentNotFoundException;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.DoctorUnavailableException;
import com.hospital.exception.InvalidDateException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.notification.EmailService;
import com.hospital.service.AppointmentService;
import com.hospital.util.Constants;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

	private final EmailService emailService;
	private final AppointmentRepository appointmentRepository;
	private final PatientRepository patientRepository;
	private final DoctorScheduleRepository doctorScheduleRepository;
	private final DoctorRepository doctorRepository;


	AppointmentServiceImpl(DoctorRepository doctorRepository, DoctorScheduleRepository doctorScheduleRepository, PatientRepository patientRepository, AppointmentRepository appointmentRepository, EmailService emailService) {
		this.doctorRepository = doctorRepository;
		this.doctorScheduleRepository = doctorScheduleRepository;
		this.patientRepository = patientRepository;
		this.appointmentRepository = appointmentRepository;
		this.emailService = emailService;
	}

	@Override
	@Transactional
	public AppointmentDTO bookAppointment(AppointmentDTO appointmentDTO) {
		
		log.info("Booking appointment: {}", appointmentDTO);
		
		validateDate(appointmentDTO.getAppointmentDate());
		validateTime(appointmentDTO.getStartTime(), appointmentDTO.getEndTime());
		
		Doctor existingDoctor = doctorRepository.findById(appointmentDTO.getDoctorId())
				.orElseThrow(()->new DoctorNotFoundException("Doctor " + Constants.NOT_FOUND + appointmentDTO.getDoctorId()));
		
		if (!existingDoctor.getIsEmployeeActive()) {
			throw new DoctorUnavailableException("Doctor is no longer active and cannot take appointments.");
		}
		
		boolean isDateUnAvailable = doctorScheduleRepository
				.existsByDoctor_StaffIdAndUnAvailableDate(existingDoctor.getStaffId(), appointmentDTO.getAppointmentDate());
		
		if (isDateUnAvailable) {
			throw new DoctorUnavailableException("Doctor is not available on : " + appointmentDTO.getAppointmentDate());
		}
		
		Patient existingPatient = patientRepository.findById(appointmentDTO.getPatientId()).orElseThrow(
				() -> new PatientNotFoundException("Patient " + Constants.NOT_FOUND + appointmentDTO.getPatientId()));

		int count=appointmentRepository.countConflictingAppointments(existingDoctor.getStaffId()
				,existingPatient.getPatientId(),appointmentDTO.getAppointmentDate(),appointmentDTO.getStartTime(),appointmentDTO.getEndTime());
		
		if (count > 0) {
			throw new AppointmentAlreadyExistsException(Constants.APPOINTMENT_EXISTS);
		}
		
		Appointment appointment = AppointmentBuilder.buildAppointmentFromDTO(appointmentDTO, existingDoctor, existingPatient, "SCHEDULED");
		Appointment savedAppointment = appointmentRepository.save(appointment);
		
		emailService.sendAppointmentConfirmation(existingPatient.getEmail(), existingPatient.getFirstName()
				, existingDoctor.getFirstName(), appointmentDTO.getAppointmentDate(), 
				appointmentDTO.getStartTime(), appointmentDTO.getEndTime());
		
		AppointmentDTO dto = AppointmentBuilder.buildDTOFromAppointment(savedAppointment);
		
		log.info("Successfully booked appointment for patient {} with doctor {} on {} from {} to {}",
				appointmentDTO.getPatientId(), appointmentDTO.getDoctorId(), appointmentDTO.getAppointmentDate(),
				appointmentDTO.getStartTime(), appointmentDTO.getEndTime());
		return dto;
	}

	@Override
	@Transactional
	public AppointmentDTO rescheduleAppointment(String appointmentId,
			RescheduleAppointmentDTO rescheduleAppointmentDTO) {
		log.info("Rescheduling appointment ID: {} to {} from {} to {}", appointmentId,
				rescheduleAppointmentDTO.getNewDate(), rescheduleAppointmentDTO.getStartTime(),
				rescheduleAppointmentDTO.getEndTime());

		validateDate(rescheduleAppointmentDTO.getNewDate());

		validateTime(rescheduleAppointmentDTO.getStartTime(), rescheduleAppointmentDTO.getEndTime());

		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + appointmentId));

		if (!appointment.getDoctor().getIsEmployeeActive()) {
			throw new DoctorUnavailableException("Doctor is no longer active and cannot take appointments.");
		}
		
		boolean isDateUnAvailable = doctorScheduleRepository
				.existsByDoctor_StaffIdAndUnAvailableDate(appointment.getDoctor().getStaffId(), rescheduleAppointmentDTO.getNewDate());

		if (isDateUnAvailable) {
			throw new DoctorUnavailableException(
					"Doctor is not available on : " + rescheduleAppointmentDTO.getNewDate());
		}
		
		int count = appointmentRepository.countConflictingAppointments(appointment.getDoctor().getStaffId(), appointment.getPatient().getPatientId(),
				rescheduleAppointmentDTO.getNewDate(), rescheduleAppointmentDTO.getStartTime(),
				rescheduleAppointmentDTO.getEndTime());
		
		
		if (count > 0) {
			throw new AppointmentAlreadyExistsException(Constants.APPOINTMENT_EXISTS);
		}
		
		appointment.setAppointmentDate(rescheduleAppointmentDTO.getNewDate());
		appointment.setStartTime(rescheduleAppointmentDTO.getStartTime());
		appointment.setEndTime(rescheduleAppointmentDTO.getEndTime());
		appointment.setStatus("SCHEDULED");
		
		Appointment updatedAppointment = appointmentRepository.save(appointment);

		log.info("Successfully rescheduled appointment ID: {} to {} from {} to {}", appointmentId,
				rescheduleAppointmentDTO.getNewDate(), rescheduleAppointmentDTO.getStartTime(),
				rescheduleAppointmentDTO.getEndTime());
		return AppointmentBuilder.buildDTOFromAppointment(updatedAppointment);
	}

	@Override
	public AppointmentDTO getAppointmentDetails(String appointmentId) {
		log.info("Fetching details for appointment ID: {}", appointmentId);

		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + appointmentId));

		return AppointmentBuilder.buildDTOFromAppointment(appointment);
	}

	@Override
	public List<AppointmentDTO> getAllAppointments() {
		log.info("Fetching all appointments");

		List<Appointment> appointments = appointmentRepository.findAll();

		return appointments.stream().map(AppointmentBuilder::buildDTOFromAppointment).collect(Collectors.toList());
	}

	@Override
	public List<AppointmentDTO> getFutureAppointmentsByDoctor(String doctorId) {
		log.info("Fetching appointments for doctor ID: {}", doctorId);

		Doctor doctor = doctorRepository.findById(doctorId)
				.orElseThrow(() -> new DoctorNotFoundException("Doctor not found with ID: " + doctorId));

		if (!doctor.getIsEmployeeActive()) {
			throw new DoctorUnavailableException("Doctor is no longer active and cannot take appointments.");
		}

		List<Appointment> appointments = appointmentRepository.findFutureAppointmentsByDoctorId(doctorId);

		return appointments.stream().map(AppointmentBuilder::buildDTOFromAppointment).collect(Collectors.toList());
	}

	@Override
	public List<AppointmentDTO> getAppointmentsOfDoctorByDate(String doctorId, LocalDate appointmentDate) {
		log.info("Fetching appointments for doctor {} on {}", doctorId, appointmentDate);

		Doctor doctor = doctorRepository.findById(doctorId)
				.orElseThrow(() -> new DoctorNotFoundException("Doctor not found with ID: " + doctorId));

		List<Appointment> appointments = appointmentRepository.findByDoctorAndDate(doctor.getStaffId(),
				appointmentDate);

		if (appointments.isEmpty()) {
			log.info("No appointments found for doctor {} on {}", doctorId, appointmentDate);
		}

		return appointments.stream().map(AppointmentBuilder::buildDTOFromAppointment).toList();
	}

	@Override
	@Transactional
	public void cancelAppointment(String appointmentId) {
		log.info("Cancelling appointment with ID: {}", appointmentId);

		Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(
				() -> new AppointmentNotFoundException("Appointment " + Constants.NOT_FOUND + appointmentId));

		appointment.setStatus("CANCELLED");
		appointmentRepository.save(appointment);

		log.info("Appointment cancelled successfully with ID: {}", appointmentId);
	}
	
	private void validateDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            throw new InvalidDateException("Appointment date must be today or later.");
        }
    }
    

    private void validateTime(LocalTime startTime, LocalTime endTime) {
        LocalTime startLimit = LocalTime.of(10, 0);
        LocalTime endLimit = LocalTime.of(17, 0);
        if(startTime.isAfter(endTime)) {
        	throw new InvalidDateException("End time cannot be before start time");
        }else if(startTime.equals(endTime)) {
        	throw new InvalidDateException("Start time and End Time can not be same");
        }
        else if (startTime.isBefore(startLimit) || endTime.isAfter(endLimit)) {
            throw new InvalidDateException("Appointment time must be between 10:00 AM and 5:00 PM.");
        }
    }

}
