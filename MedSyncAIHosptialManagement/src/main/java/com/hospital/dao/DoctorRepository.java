package com.hospital.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, String> {

	List<Doctor> findByFirstNameContainingIgnoreCase(String name);

}
