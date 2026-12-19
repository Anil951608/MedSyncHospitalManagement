package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
public class Patient {

	@Id
	private String patientId;
	
	@Column(nullable = false)
	private String firstName;
	
	@Column(nullable = false)
	private String lastName;
	
	@Column(unique =  true)
	private String email;
	
	private String phoneNumber;
	
	@Column(nullable = false)
	private String gender;
	
	private LocalDate dateOfBirth;
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "address_id")
	private Address address;
	
	@OneToMany(mappedBy = "patient",cascade = CascadeType.ALL,orphanRemoval = true)
	@ToString.Exclude
	private List<Appointment> appointments;

	@PrePersist
	private void generatePatientId() {
		if (this.patientId == null) {
			String yearMonth = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));

			String randomDigit = String.format("%06d", new Random().nextInt(1_000_000));

			this.patientId = yearMonth + randomDigit;
		}
	}

}
