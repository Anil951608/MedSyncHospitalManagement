package com.hospital.service;

import java.util.List;

import com.hospital.dto.BedDTO;
import com.hospital.dto.RoomDTO;

public interface RoomService {

	RoomDTO addRoom(RoomDTO roomDTO);

	BedDTO addBedToRoom(String roomNumber, BedDTO bedDTO);

	RoomDTO updateRoom(String roomNumber, RoomDTO roomDTO);

	void deleteRoom(String roomNumber);

	BedDTO updateBed(String bedNumber, BedDTO bedDTO);

	void deleteBed(String bedNumber);

	void assignBedToPatient(String bedNumber, String patientId);

	void vacateBed(String bedNumber);

	List<BedDTO> getAvailableBedsInRoom(String roomNumber);

	List<BedDTO> getAllAvailableBeds();

	BedDTO getBedDetailsByPatientId(String patientId);

}
