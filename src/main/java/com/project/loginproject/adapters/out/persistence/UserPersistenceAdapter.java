package com.project.loginproject.adapters.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;
import com.project.loginproject.repositories.RolesRepository;
import com.project.loginproject.repositories.UsersRepository;

@Repository
public class UserPersistenceAdapter implements UserPersistencePort {

	private final UsersRepository usersRepository;
	private final RolesRepository rolesRepository;

	public UserPersistenceAdapter(UsersRepository usersRepository, RolesRepository rolesRepository) {
		this.usersRepository = usersRepository;
		this.rolesRepository = rolesRepository;
	}

	@Override
	public Users findByEmail(String email) {
		return usersRepository.findByEmail(email);
	}

	@Override
	public Users findByPassword(String password) {
		return usersRepository.findByPassword(password);
	}

	@Override
	public Boolean existsByEmail(String email) {
		return usersRepository.existsByEmail(email);
	}

	@Override
	public Users save(Users user) {
		return usersRepository.save(user);
	}

	@Override
	public Optional<Role> findRoleByName(String name) {
		return rolesRepository.findByName(name);
	}

	@Override
	public Role saveRole(Role role) {
		return rolesRepository.save(role);
	}
}
