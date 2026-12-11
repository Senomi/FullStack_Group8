package com.sis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SisBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SisBackendApplication.class, args);
	}
	
}
