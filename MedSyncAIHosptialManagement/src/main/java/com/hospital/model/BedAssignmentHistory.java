package com.hospital.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity

@Data

@AllArgsConstructor

@NoArgsConstructor
public class BedAssignmentHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long bedAssignHistoryId;

	@ManyToOne
	@JoinColumn(name = "bed_number", nullable = false)
	private Bed bed;

	@ManyToOne
	@JoinColumn(name = "patient_id", nullable = false)
	private Patient patient;

	@Column(nullable = false)
	private LocalDateTime assignAt;

	@Column(nullable = false)
	private LocalDateTime vacateAt;

}
