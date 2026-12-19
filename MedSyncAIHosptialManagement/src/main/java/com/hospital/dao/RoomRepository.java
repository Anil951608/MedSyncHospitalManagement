package com.hospital.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Room;

public interface RoomRepository extends JpaRepository<Room, String> {

}
