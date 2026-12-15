package com.project.loginproject.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.application.port.out.PasswordHashPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.application.usecase.UsersUseCase;
import com.project.loginproject.domain.model.UserRole;

@Configuration
public class config {

	@Bean
	UsersOperations usersOperations(UserPersistencePort userPersistence, PasswordHashPort passwordHash) {
		return new UsersUseCase(userPersistence, passwordHash);
	}

	@Bean
	CommandLineRunner initializeRoles(UsersOperations usersOperations) {
		return args -> {
			usersOperations.saveRole(new UserRole(1, "ADMIN"));
			usersOperations.saveRole(new UserRole(2, "USER"));
		};
	}
}
