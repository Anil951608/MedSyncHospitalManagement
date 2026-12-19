package com.hospital.service;

import com.hospital.dto.LoginDTO;
import com.hospital.model.User;

public interface UserService {

	User resetPassword(LoginDTO loginDTO);

}
