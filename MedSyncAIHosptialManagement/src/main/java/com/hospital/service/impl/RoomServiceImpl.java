package com.hospital.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.builder.BedBuilder;
import com.hospital.builder.RoomBuilder;
import com.hospital.dao.BedAssignmentHistoryRepository;
import com.hospital.dao.BedRepository;
import com.hospital.dao.PatientRepository;
import com.hospital.dao.RoomRepository;
import com.hospital.dto.BedDTO;
import com.hospital.dto.RoomDTO;
import com.hospital.exception.BedAssignmentNotFoundException;
import com.hospital.exception.BedNotAvailableException;
import com.hospital.exception.BedNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.exception.RoomNotFoundException;
import com.hospital.model.Bed;
import com.hospital.model.BedAssignmentHistory;
import com.hospital.model.Patient;
import com.hospital.model.Room;
import com.hospital.service.RoomService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RoomServiceImpl implements RoomService {

	private final BedAssignmentHistoryRepository bedAssignmentHistoryRepository;
	private final PatientRepository patientRepository;
	private final BedRepository bedRepository;
	private final RoomRepository roomRepository;

	RoomServiceImpl(RoomRepository roomRepository, BedRepository bedRepository, PatientRepository patientRepository, BedAssignmentHistoryRepository bedAssignmentHistoryRepository) {
		this.roomRepository = roomRepository;
		this.bedRepository = bedRepository;
		this.patientRepository = patientRepository;
		this.bedAssignmentHistoryRepository = bedAssignmentHistoryRepository;
	}

	@Override
	public RoomDTO addRoom(RoomDTO roomDTO) {
        log.info("Adding new room: {}", roomDTO);
        Room room = RoomBuilder.buildRoomFromDTO(roomDTO);
        Room savedRoom = roomRepository.save(room);
        log.info("Room added successfully: {}", savedRoom.getRoomNumber());
        return RoomBuilder.buildDTOFromRoom(savedRoom);
    }

	@Override
	public BedDTO addBedToRoom(String roomNumber, BedDTO bedDTO) {
        log.info("Adding new bed to room {}: {}", roomNumber, bedDTO);
        Room room = roomRepository.findById(roomNumber)
                .orElseThrow(() -> new RoomNotFoundException("Room not found: " + roomNumber));
        Bed bed = BedBuilder.buildBedFromDto(bedDTO, room);
        Bed savedBed = bedRepository.save(bed);
        log.info("Bed {} added to room {}", savedBed.getBedNumber(), roomNumber);
        return BedBuilder.buildBedDTOFromBed(savedBed);
    }

	@Transactional
	@Override
	public RoomDTO updateRoom(String roomNumber, RoomDTO roomDTO) {
        log.info("Updating room details for room {}", roomNumber);
        
        Room existingRoom = roomRepository.findById(roomNumber)
                .orElseThrow(() -> {
                    log.error("Room not found: {}", roomNumber);
                    return new RoomNotFoundException("Room not found: " + roomNumber);
                });

        existingRoom.setRoomType(roomDTO.getRoomType());
        existingRoom.setCapacity(roomDTO.getCapacity());

        Room updatedRoom = roomRepository.save(existingRoom);
        log.info("Room {} updated successfully", roomNumber);
        
        return RoomBuilder.buildDTOFromRoom(updatedRoom);
    }

	@Transactional
	@Override
	public void deleteRoom(String roomNumber) {
        log.info("Deleting room {}", roomNumber);

        Room room = roomRepository.findById(roomNumber)
                .orElseThrow(() -> {
                    log.error("Room not found: {}", roomNumber);
                    return new RoomNotFoundException("Room not found: " + roomNumber);
                });

        roomRepository.delete(room);
        log.info("Room {} deleted successfully", roomNumber);
    }

	@Transactional
	@Override
	public BedDTO updateBed(String bedNumber, BedDTO bedDTO) {
        log.info("Updating bed details for bed {}", bedNumber);

        Bed existingBed = bedRepository.findById(bedNumber)
                .orElseThrow(() -> {
                    log.error("Bed not found: {}", bedNumber);
                    return new BedNotFoundException("Bed not found: " + bedNumber);
                });

        existingBed.setIsOccupied(bedDTO.getIsOccupied());

        Bed updatedBed = bedRepository.save(existingBed);
        log.info("Bed {} updated successfully", bedNumber);
        
        return BedBuilder.buildBedDTOFromBed(updatedBed);
    }

	@Transactional
	@Override
	public void deleteBed(String bedNumber) {
        log.info("Deleting bed {}", bedNumber);

        Bed bed = bedRepository.findById(bedNumber)
                .orElseThrow(() -> {
                    log.error("Bed not found: {}", bedNumber);
                    return new BedNotFoundException("Bed not found: " + bedNumber);
                });

        bedRepository.delete(bed);
        log.info("Bed {} deleted successfully", bedNumber);
    }

	@Transactional
	@Override
	public void assignBedToPatient(String bedNumber, String patientId) {
        log.info("Assigning bed {} to patient {}", bedNumber, patientId);
        Bed bed = bedRepository.findById(bedNumber)
                .orElseThrow(() -> new BedNotFoundException("Bed not found: " + bedNumber));
        if (bed.getIsOccupied()) {
            throw new BedNotAvailableException("Bed is already occupied: " + bedNumber);
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found: " + patientId));
        bed.setIsOccupied(true);
        bed.setPatient(patient);
        bedRepository.save(bed);

        BedAssignmentHistory history = new BedAssignmentHistory(null, bed, patient, LocalDateTime.now(), null);
        bedAssignmentHistoryRepository.save(history);
        log.info("Bed {} successfully assigned to patient {}", bedNumber, patientId);
    }

	@Transactional
	@Override
	public void vacateBed(String bedNumber) {
        log.info("Vacating bed {}", bedNumber);
        Bed bed = bedRepository.findById(bedNumber)
                .orElseThrow(() -> new BedNotFoundException("Bed not found: " + bedNumber));
        if (!bed.getIsOccupied()) {
            log.warn("Bed {} is already vacant", bedNumber);
            return;
        }
        bed.setIsOccupied(false);
        bed.setPatient(null);
        bedRepository.save(bed);

        BedAssignmentHistory history = bedAssignmentHistoryRepository.findByBedAndVacateAtIsNull(bed)
                .orElseThrow(() -> new BedAssignmentNotFoundException("No active assignment found for bed: " + bedNumber));
        history.setVacateAt(LocalDateTime.now());
        bedAssignmentHistoryRepository.save(history);
        log.info("Bed {} vacated successfully", bedNumber);
    }

	@Override
	public List<BedDTO> getAvailableBedsInRoom(String roomNumber) {
        log.info("Fetching available beds for room {}", roomNumber);
        List<Bed> availableBeds = bedRepository.findByRoom_RoomNumberAndIsOccupiedFalse(roomNumber);
        return availableBeds.stream()
                .map(BedBuilder::buildBedDTOFromBed)
                .collect(Collectors.toList());
    }

	@Override
	public List<BedDTO> getAllAvailableBeds() {
    	log.info("Fetching available beds");
    	List<Bed> availableBeds = bedRepository.findByIsOccupiedFalse();
    	return availableBeds.stream()
                .map(BedBuilder::buildBedDTOFromBed)
                .collect(Collectors.toList());
    }

	@Override
	public BedDTO getBedDetailsByPatientId(String patientId) {
        log.info("Fetching bed details for patient {}", patientId);
        
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->  new PatientNotFoundException("Patient not found: " + patientId));

        Bed bed = bedRepository.findByPatient(patient)
                .orElseThrow(() -> new BedNotFoundException("No bed assigned to patient: " + patientId) );

        log.info("Patient {} has bed {}", patientId, bed.getBedNumber());
        return BedBuilder.buildBedDTOFromBed(bed);
    }

}
