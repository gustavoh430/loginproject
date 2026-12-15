package com.project.loginproject.application.usecase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;
import com.project.loginproject.services.exceptions.ResourceNotFoundException;

@Service
public class UsersUseCase implements UsersOperations {

	private final UserPersistencePort userPersistence;

	public UsersUseCase(UserPersistencePort userPersistence) {
		this.userPersistence = userPersistence;
	}

	@Override
	public Users findByEmail(String email) {
		Optional<Users> obj = Optional.of(userPersistence.findByEmail(email));
		return obj.orElseThrow(() -> new ResourceNotFoundException(email));
	}

	@Override
	public Users findByPassword(String password) {
		Optional<Users> obj = Optional.of(userPersistence.findByPassword(password));
		return obj.orElseThrow(() -> new ResourceNotFoundException(password));
	}

	@Override
	public boolean nonNullFields(String users) {
		Boolean obj = users.isBlank();
		return obj;
	}

	@Override
	public Boolean existsByEmail(String username) {
		return userPersistence.existsByEmail(username);
	}

	@Override
	public Users save(Users user) {
		PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		Role roles = userPersistence.findRoleByName("USER").get();
		user.setRoles(Collections.singletonList(roles));
		return userPersistence.save(user);
	}

	@Override
	public void SetAuthoritiesService(SetAuthoritiesDTO authorities) {
		List<Role> listRoles = new ArrayList<>();

		try {
			Role roles = userPersistence.findRoleByName(authorities.getRole()).get();
			Users user = Optional.of(userPersistence.findByEmail(authorities.getEmail())).get();

			listRoles.add(roles);
			user.setRoles(listRoles);
			userPersistence.save(user);
		} catch (Exception e) {
			throw new ResourceNotFoundException("Email or Role does not exist");
		}
	}

	@Override
	public Role saveRole(Role roles) {
		return userPersistence.saveRole(roles);
	}
}
