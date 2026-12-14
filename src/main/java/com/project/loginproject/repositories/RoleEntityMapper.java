package com.project.loginproject.repositories;

import org.springframework.stereotype.Component;

import com.project.loginproject.domain.Role;

@Component
public class RoleEntityMapper {

	public Role toDomain(com.project.loginproject.entities.Role entity) {
		if (entity == null) {
			return null;
		}
		return new Role(entity.getId(), entity.getName());
	}

	public com.project.loginproject.entities.Role toEntity(Role domain) {
		if (domain == null) {
			return null;
		}
		com.project.loginproject.entities.Role entity = new com.project.loginproject.entities.Role();
		entity.setId(domain.getId());
		entity.setName(domain.getName());
		return entity;
	}
}
