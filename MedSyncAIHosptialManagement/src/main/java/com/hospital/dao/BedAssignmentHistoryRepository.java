package com.hospital.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Bed;
import com.hospital.model.BedAssignmentHistory;

public interface BedAssignmentHistoryRepository extends JpaRepository<BedAssignmentHistory, Long> {

	Optional<BedAssignmentHistory> findByBedAndVacateAtIsNull(Bed bed);

}
