package com.hospital.service;

import java.time.LocalDate;
import java.util.List;

import com.hospital.dto.AppointmentDTO;
import com.hospital.dto.RescheduleAppointmentDTO;

public interface AppointmentService {

	AppointmentDTO bookAppointment(AppointmentDTO appointmentDTO);

	AppointmentDTO rescheduleAppointment(String appointmentId, RescheduleAppointmentDTO rescheduleAppointmentDTO);

	AppointmentDTO getAppointmentDetails(String appointmentId);

	List<AppointmentDTO> getAllAppointments();

	List<AppointmentDTO> getFutureAppointmentsByDoctor(String doctorId);

	List<AppointmentDTO> getAppointmentsOfDoctorByDate(String doctorId, LocalDate appointmentDate);

	void cancelAppointment(String appointmentId);

}
