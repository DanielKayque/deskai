package com.ai.deskai;

import org.springframework.boot.SpringApplication;

public class TestDeskaiApplication {

	public static void main(String[] args) {
		SpringApplication.from(DeskaiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
