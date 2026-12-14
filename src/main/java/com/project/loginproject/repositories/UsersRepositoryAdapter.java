package com.project.loginproject.repositories;

import org.springframework.stereotype.Component;

import com.project.loginproject.application.ports.UserRepositoryPort;
import com.project.loginproject.domain.Users;

@Component
public class UsersRepositoryAdapter implements UserRepositoryPort {

	private final UsersRepository repository;
	private final UserEntityMapper mapper;

	public UsersRepositoryAdapter(UsersRepository repository, UserEntityMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Override
	public Users findByEmail(String email) {
		return mapper.toDomain(repository.findByEmail(email));
	}

	@Override
	public Users findByPassword(String password) {
		return mapper.toDomain(repository.findByPassword(password));
	}

	@Override
	public boolean existsByEmail(String email) {
		return repository.existsByEmail(email);
	}

	@Override
	public Users save(Users user) {
		return mapper.toDomain(repository.save(mapper.toEntity(user)));
	}
}
