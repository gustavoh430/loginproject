package com.project.loginproject.repositories;

import org.springframework.stereotype.Component;

import com.project.loginproject.application.ports.RoleRepositoryPort;
import com.project.loginproject.domain.Role;

@Component
public class RolesRepositoryAdapter implements RoleRepositoryPort {

	private final RolesRepository repository;
	private final RoleEntityMapper mapper;

	public RolesRepositoryAdapter(RolesRepository repository, RoleEntityMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Override
	public Role findByName(String name) {
		return mapper.toDomain(repository.findByName(name).orElse(null));
	}

	@Override
	public Role save(Role role) {
		return mapper.toDomain(repository.save(mapper.toEntity(role)));
	}
}
