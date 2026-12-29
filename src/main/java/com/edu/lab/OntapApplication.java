package com.edu.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OntapApplication {

	public static void main(String[] args) {
		SpringApplication.run(OntapApplication.class, args);
	}

}
