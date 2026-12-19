package com.hospital.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.dto.LoginDTO;
import com.hospital.exception.InvalidCredentialsException;
import com.hospital.exception.PasswordDoesntExistException;
import com.hospital.model.User;
import com.hospital.security.JwtService;
import com.hospital.security.SecurityUser;
import com.hospital.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;
	private final SecurityUser securityUser;
	private final UserService userService;

	AuthController(SecurityUser securityUser, PasswordEncoder passwordEncoder, JwtService jwtService,
			UserService userService) {
		this.securityUser = securityUser;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.userService = userService;
	}

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody LoginDTO loginDTO) {
		try {
			UserDetails userDetails = securityUser.loadUserByUsername(loginDTO.getUserEmail());
			if (passwordEncoder.matches(loginDTO.getPassword(), userDetails.getPassword())) {
				Map<String, Object> extraClaims = new HashMap<>();
				extraClaims.put("roles", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority)
						.collect(Collectors.toList()));
				String token = jwtService.generateToken(extraClaims, loginDTO.getUserEmail());
				return ResponseEntity.ok(token);
			} else {
				throw new InvalidCredentialsException("Invalid Credentials");
			}

		} catch (UsernameNotFoundException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("user not found");
		} catch (InvalidCredentialsException | PasswordDoesntExistException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
		}
	}

	@PostMapping("/reset-password")
	public ResponseEntity<String> resetPassword(@RequestBody LoginDTO loginDTO) {
		User user = userService.resetPassword(loginDTO);
		return new ResponseEntity<String>(user.getStaff().getStaffId(), HttpStatus.OK);
	}
}
