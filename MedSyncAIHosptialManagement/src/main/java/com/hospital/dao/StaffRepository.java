package com.hospital.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Staff;

public interface StaffRepository extends JpaRepository<Staff, String> {

	List<Staff> findByFirstNameContainingIgnoreCase(String name);

	Optional<Staff> findByUserEmail(String adminEmail);


	Optional<Staff> findUserByUser_UserId(Long userId);

}
