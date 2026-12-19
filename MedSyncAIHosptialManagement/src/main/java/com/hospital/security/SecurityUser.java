package com.hospital.security;

import com.hospital.dao.StaffRepository;
import java.util.ArrayList;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.hospital.dao.UserRepository;
import com.hospital.exception.InvalidCredentialsException;
import com.hospital.exception.PasswordDoesntExistException;
import com.hospital.exception.StaffNotFoundException;
import com.hospital.model.Staff;
import com.hospital.model.User;

@Service
public class SecurityUser implements UserDetailsService {

	private final StaffRepository staffRepository;
	private final UserRepository userRepository;

	SecurityUser(UserRepository userRepository, StaffRepository staffRepository) {
		this.userRepository = userRepository;
		this.staffRepository = staffRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findUserByEmail(username);

		if (user == null) {
			throw new InvalidCredentialsException("Invalid Email");
		}
		Staff existingStaff = staffRepository.findUserByUser_UserId(user.getUserId())
				.orElseThrow(() -> new StaffNotFoundException("No staff found with name: " + user.getUserId()));

		if (existingStaff.getCanLogin() == false) {
			throw new InvalidCredentialsException("Don't Have Permission to Login");
		}

		if (user.getPassword().equals("0000")) {
			throw new PasswordDoesntExistException("Please reset your password first");
		}

		ArrayList<GrantedAuthority> authorities = new ArrayList<>();
		String role = user.getRole().toUpperCase(); // here we have to add role with "ROLE_"
		if (!user.getRole().startsWith("ROLE_")) {
			role = "ROLE_" + role;
		}
		authorities.add(new SimpleGrantedAuthority(role));

		return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
	}

}
