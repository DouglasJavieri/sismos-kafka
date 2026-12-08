package com.example.sismo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SismoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SismoApplication.class, args);
	}

}
