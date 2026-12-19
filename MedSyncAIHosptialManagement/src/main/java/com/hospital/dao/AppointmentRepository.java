package com.hospital.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, String> {

	@Query("SELECT COUNT(a) FROM Appointment a "
			+ "WHERE a.appointmentDate =:appointmentDate "
			+ "AND NOT (a.endTime<=:startTime OR a.startTime>=:endTime)"
			+ " AND(a.doctor.staffId=:staffId OR a.patient.patientId=:patientId)"
			+ "AND a.status <> 'CANCELLED'")
	int countConflictingAppointments(
			@Param("staffId") String staffId
			,@Param("patientId") String patientId
			,@Param("appointmentDate") LocalDate appointmentDate
			,@Param("startTime") LocalTime startTime
			,@Param("endTime") LocalTime endTime
			);

	@Query("SELECT a FROM Appointment a "
			+ "WHERE a.doctor.staffId=:doctorId "
			+ "AND a.status <> 'CANCELLED' "
			+ "AND a.appointmentDate >= CURRENT_DATE")
	List<Appointment> findFutureAppointmentsByDoctorId(@Param("doctorId") String doctorId);

	@Query("SELECT a FROM Appointment a "
			+ "WHERE a.doctor.staffId=:staffId "
			+ "AND a.status <> 'CANCELLED' "
			+ "AND a.appointmentDate=:appointmentDate")
	List<Appointment> findByDoctorAndDate(@Param("staffId") String staffId, @Param("appointmentDate") LocalDate appointmentDate);

}
