package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Appointment {

	@Id
	private String appointmentId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "doctor_id", nullable = false)
	private Doctor doctor;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "patuent_id", nullable = false)
	@ToString.Exclude
	private Patient patient;

	@Column(nullable = false)
	private LocalDate appointmentDate;

	@Column(nullable = false)
	private LocalTime startTime;

	@Column(nullable = false)
	private LocalTime endTime;

	@Column(nullable = false)
	private String status;

	private String notes;

	@PrePersist
	private void generateAppointmentId() {
		if (this.appointmentId == null && this.doctor != null) {
			String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHMMSS"));

			String doctorSuffix = doctor.getStaffId().length() > 4
					? doctor.getStaffId().substring(doctor.getStaffId().length() - 4)
					: doctor.getStaffId();

			this.appointmentId = timeStamp + doctorSuffix;
		}
	}

}
