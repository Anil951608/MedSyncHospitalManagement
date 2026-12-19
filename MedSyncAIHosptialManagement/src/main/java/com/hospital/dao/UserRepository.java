package com.hospital.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	User findUserByEmail(String username);

}
