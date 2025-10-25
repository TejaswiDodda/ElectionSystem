package com.election.electionsystem;

import com.election.electionsystem.service.ElectionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ElectionsystemApplication implements CommandLineRunner {

	private final ElectionService electionService;

	public ElectionsystemApplication(ElectionService electionService) {
		this.electionService = electionService;
	}

	public static void main(String[] args) {
		SpringApplication.run(ElectionsystemApplication.class, args);
	}

	@Override
	public void run(String... args) {
		electionService.processElection();
	}
}
