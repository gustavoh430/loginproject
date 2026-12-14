package com.project.loginproject.application.ports;

import com.project.loginproject.domain.Role;

public interface RoleRepositoryPort {

	Role findByName(String name);

	Role save(Role role);
}
