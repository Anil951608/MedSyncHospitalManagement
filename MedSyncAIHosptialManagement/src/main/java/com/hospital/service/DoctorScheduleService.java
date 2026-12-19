package com.hospital.service;

import java.time.LocalDate;
import java.util.List;

public interface DoctorScheduleService {

	void markDoctorUnavilable(String doctorId, List<LocalDate> dates);

	void removeUnavailableDates(String doctorId, List<LocalDate> dates);

	boolean isDoctorAvailable(String doctorId, LocalDate date);

}
