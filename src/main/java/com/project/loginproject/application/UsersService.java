package com.project.loginproject.application;

import java.util.Collections;

import com.project.loginproject.application.ports.PasswordEncoderPort;
import com.project.loginproject.application.ports.RoleRepositoryPort;
import com.project.loginproject.application.ports.UserRepositoryPort;
import com.project.loginproject.domain.Role;
import com.project.loginproject.domain.Users;
import com.project.loginproject.services.exceptions.ResourceNotFoundException;

public class UsersService {

	private final UserRepositoryPort userRepository;
	private final RoleRepositoryPort roleRepository;
	private final PasswordEncoderPort passwordEncoder;

	public UsersService(UserRepositoryPort userRepository, RoleRepositoryPort roleRepository,
			PasswordEncoderPort passwordEncoder) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Users findByEmail(String email) {
		Users user = userRepository.findByEmail(email);
		if (user == null) {
			throw new ResourceNotFoundException(email);
		}
		return user;
	}

	public Users findByPassword(String password) {
		Users user = userRepository.findByPassword(password);
		if (user == null) {
			throw new ResourceNotFoundException(password);
		}
		return user;
	}

	public boolean nonNullFields(String value) {
		return value == null || value.isBlank();
	}

	public Boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}

	public Users save(Users user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		Role role = roleRepository.findByName("USER");
		if (role == null) {
			throw new ResourceNotFoundException("USER");
		}
		user.setRoles(Collections.singletonList(role));
		return userRepository.save(user);
	}

	public void setAuthoritiesService(String email, String authority) {
		Role role = roleRepository.findByName(authority);
		Users user = userRepository.findByEmail(email);
		if (role == null || user == null) {
			throw new ResourceNotFoundException("Email or Role does not exist");
		}
		user.setRoles(Collections.singletonList(role));
		userRepository.save(user);
	}

	public Role saveRole(Role role) {
		return roleRepository.save(role);
	}
}
