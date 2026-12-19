package com.hospital.service.impl;

import com.hospital.dao.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hospital.dto.LoginDTO;
import com.hospital.exception.InvalidCredentialsException;
import com.hospital.model.User;
import com.hospital.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;

	UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public User resetPassword(LoginDTO loginDTO) {
		User user = userRepository.findUserByEmail(loginDTO.getUserEmail());
		if (user == null) {
			throw new InvalidCredentialsException("Invalid Email");
		}
		user.setPassword(passwordEncoder.encode(loginDTO.getPassword()));
		return userRepository.save(user);
	}

}
