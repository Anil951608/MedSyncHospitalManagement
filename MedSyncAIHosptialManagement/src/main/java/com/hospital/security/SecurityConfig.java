package com.hospital.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

	private final SecurityUser securityUser;
	private final JwtAuthFilter jwtAuthFilter;

	SecurityConfig(JwtAuthFilter jwtAuthFilter, SecurityUser securityUser) {
		this.jwtAuthFilter = jwtAuthFilter;
		this.securityUser = securityUser;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		return http.csrf(csrf -> csrf.disable()).cors(cors -> cors.disable())
				.authorizeHttpRequests(request -> request.requestMatchers("/auth/**").permitAll())
				.authorizeHttpRequests(request -> request
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll())
				.authorizeHttpRequests(request -> request.requestMatchers("/h2-console/**").permitAll())
				.authorizeHttpRequests(
						request -> request.requestMatchers("/rooms/**").hasAnyRole("SUPERADMIN", "ADMIN"))
				.authorizeHttpRequests(
						request -> request.requestMatchers("/staff/**").hasAnyRole("SUPERADMIN", "ADMIN"))
				.authorizeHttpRequests(request -> request.requestMatchers("/doctor-schedule/**")
						.hasAnyRole("SUPERADMIN", "ADMIN", "DOCTOR"))
				.authorizeHttpRequests(request -> request.anyRequest().authenticated())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authenticationProvider(authenticaionProvider())
				.headers(header -> header.frameOptions(frame -> frame.disable()))
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class).build();

	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	AuthenticationProvider authenticaionProvider() {
		DaoAuthenticationProvider daoAuthProvider = new DaoAuthenticationProvider(securityUser);
		daoAuthProvider.setPasswordEncoder(passwordEncoder());
		return daoAuthProvider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
