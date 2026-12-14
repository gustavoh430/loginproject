package com.project.loginproject.repositories;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.project.loginproject.domain.Role;
import com.project.loginproject.domain.Users;

@Component
public class UserEntityMapper {

	public Users toDomain(com.project.loginproject.entities.Users entity) {
		if (entity == null) {
			return null;
		}

		Users domain = new Users();
		domain.setId(entity.getId());
		domain.setName(entity.getName());
		domain.setAge(entity.getAge());
		domain.setEmail(entity.getEmail());
		domain.setPassword(entity.getPassword());
		domain.setPasswordConfirm(entity.getPasswordConfirm());

		List<Role> roles = new ArrayList<>();
		if (entity.getRoles() != null) {
			for (com.project.loginproject.entities.Role role : entity.getRoles()) {
				roles.add(toDomainRole(role));
			}
		}
		domain.setRoles(roles);
		return domain;
	}

	public com.project.loginproject.entities.Users toEntity(Users domain) {
		if (domain == null) {
			return null;
		}

		com.project.loginproject.entities.Users entity = new com.project.loginproject.entities.Users();
		entity.setId(domain.getId());
		entity.setName(domain.getName());
		entity.setAge(domain.getAge());
		entity.setEmail(domain.getEmail());
		entity.setPassword(domain.getPassword());

		List<com.project.loginproject.entities.Role> roles = new ArrayList<>();
		if (domain.getRoles() != null) {
			for (Role role : domain.getRoles()) {
				roles.add(toEntityRole(role));
			}
		}
		entity.setRoles(roles);
		return entity;
	}

	private Role toDomainRole(com.project.loginproject.entities.Role entity) {
		if (entity == null) {
			return null;
		}
		return new Role(entity.getId(), entity.getName());
	}

	private com.project.loginproject.entities.Role toEntityRole(Role domain) {
		if (domain == null) {
			return null;
		}
		com.project.loginproject.entities.Role entity = new com.project.loginproject.entities.Role();
		entity.setId(domain.getId());
		entity.setName(domain.getName());
		return entity;
	}
}
