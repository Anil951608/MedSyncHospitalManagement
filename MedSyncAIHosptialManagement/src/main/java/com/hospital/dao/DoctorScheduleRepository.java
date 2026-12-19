package com.hospital.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.model.DoctorSchedule;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

	@Query("SELECT ds.unAvailableDate FROM DoctorSchedule ds WHERE ds.doctor.staffId=:doctorId ")
	List<LocalDate> findUnavailableDatesByDoctorId(@Param("doctorId") String doctorId);

	void deleteByDoctor_StaffIdAndUnAvailableDateIn(String doctorId, List<LocalDate> dates);

	boolean existsByDoctor_StaffIdAndUnAvailableDate(String doctorId, LocalDate date);

}
