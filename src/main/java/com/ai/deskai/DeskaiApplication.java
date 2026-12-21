package com.ai.deskai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DeskaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeskaiApplication.class, args);
	}

}
