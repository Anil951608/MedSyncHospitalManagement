package com.hospital.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Bed;
import com.hospital.model.Patient;

public interface BedRepository extends JpaRepository<Bed, String> {

	List<Bed> findByRoom_RoomNumberAndIsOccupiedFalse(String roomNumber);

	List<Bed> findByIsOccupiedFalse();

	Optional<Bed> findByPatient(Patient patient);

}
