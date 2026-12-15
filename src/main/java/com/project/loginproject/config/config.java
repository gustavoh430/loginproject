package com.project.loginproject.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.entities.Role;

@Configuration
public class config implements CommandLineRunner {

	private final UsersOperations usersOperations;

	public config(UsersOperations usersOperations) {
		this.usersOperations = usersOperations;
	}

	@Override
	public void run(String... args) throws Exception {
		Set<Role> role = new HashSet<>();
		Role role1 = new Role(1, "ADMIN");
		Role role2 = new Role(2, "USER");

		role.add(role1);
		role.add(role2);
		usersOperations.saveRole(role1);
		usersOperations.saveRole(role2);
	}
}
