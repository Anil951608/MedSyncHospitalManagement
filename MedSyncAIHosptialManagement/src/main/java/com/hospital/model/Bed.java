package com.hospital.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Bed {

	@Id
	@Column(nullable = false)
	private String bedNumber;

	private Boolean isOccupied;

	@ManyToOne
	@JoinColumn(name = "room_number", nullable = false)
	private Room room;

	@ManyToOne
	@JoinColumn(name = "patient_id", nullable = true)
	private Patient patient;

	@OneToMany(mappedBy = "bed", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<BedAssignmentHistory> assignmentHistory;

}
