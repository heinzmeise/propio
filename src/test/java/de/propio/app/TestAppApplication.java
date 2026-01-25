package de.propio.app;

import org.springframework.boot.SpringApplication;

import de.propio.Application;

public class TestAppApplication {

	public static void main(String[] args) {
		SpringApplication.from(Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
