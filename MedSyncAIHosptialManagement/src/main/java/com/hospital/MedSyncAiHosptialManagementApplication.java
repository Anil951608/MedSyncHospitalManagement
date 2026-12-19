package com.hospital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class MedSyncAiHosptialManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedSyncAiHosptialManagementApplication.class, args);
	}

}
