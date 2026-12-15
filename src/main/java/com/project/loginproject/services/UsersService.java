package com.project.loginproject.services;

import org.springframework.stereotype.Service;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;

@Service
public class UsersService implements UsersOperations {

	private final UsersOperations usersOperations;

	public UsersService(UsersOperations usersOperations) {
		this.usersOperations = usersOperations;
	}

	@Override
	public Users findByEmail(String email) {
		return usersOperations.findByEmail(email);
	}

	@Override
	public Users findByPassword(String password) {
		return usersOperations.findByPassword(password);
	}

	@Override
	public boolean nonNullFields(String users) {
		return usersOperations.nonNullFields(users);
	}

	@Override
	public Boolean existsByEmail(String username) {
		return usersOperations.existsByEmail(username);
	}

	@Override
	public Users save(Users user) {
		return usersOperations.save(user);
	}

	@Override
	public void SetAuthoritiesService(SetAuthoritiesDTO authorities) {
		usersOperations.SetAuthoritiesService(authorities);
	}

	@Override
	public Role saveRole(Role roles) {
		return usersOperations.saveRole(roles);
	}
}
