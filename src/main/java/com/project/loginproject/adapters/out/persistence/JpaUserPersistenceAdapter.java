package com.project.loginproject.adapters.out.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;
import com.project.loginproject.observability.Observability;
import com.project.loginproject.repositories.RolesRepository;
import com.project.loginproject.repositories.UsersRepository;

@Repository
public class JpaUserPersistenceAdapter implements UserPersistencePort, UserDetailsLookupPort {

	private final UsersRepository usersRepository;
	private final RolesRepository rolesRepository;

	public JpaUserPersistenceAdapter(UsersRepository usersRepository, RolesRepository rolesRepository) {
		this.usersRepository = usersRepository;
		this.rolesRepository = rolesRepository;
	}

	@Override
	public UserAccount findByEmail(String email) {
		return Observability.observe("user.persistence.find_by_email",
				() -> toModel(usersRepository.findByEmail(email)));
	}

	@Override
	public UserAccount findByPassword(String password) {
		return Observability.observe("user.persistence.find_by_password",
				() -> toModel(usersRepository.findByPassword(password)));
	}

	@Override
	public Boolean existsByEmail(String email) {
		return Observability.observe("user.persistence.exists_by_email",
				() -> usersRepository.existsByEmail(email));
	}

	@Override
	public UserAccount save(UserAccount user) {
		return Observability.observe("user.persistence.save",
				() -> toModel(usersRepository.save(toEntity(user))));
	}

	@Override
	public Optional<UserRole> findRoleByName(String name) {
		return Observability.observe("user.persistence.find_role_by_name",
				() -> rolesRepository.findByName(name).map(this::toModel));
	}

	@Override
	public UserRole saveRole(UserRole role) {
		return Observability.observe("user.persistence.save_role",
				() -> toModel(rolesRepository.save(toEntity(role))));
	}

	private UserAccount toModel(Users entity) {
		if (entity == null) {
			return null;
		}

		List<UserRole> roles = new ArrayList<>();
		for (Role role : entity.getRoles()) {
			roles.add(toModel(role));
		}

		return new UserAccount(entity.getId(), entity.getName(), entity.getAge(), entity.getEmail(),
				entity.getPassword(), roles);
	}

	private Users toEntity(UserAccount model) {
		if (model == null) {
			return null;
		}

		Users entity = new Users();
		entity.setId(model.getId());
		entity.setName(model.getName());
		entity.setAge(model.getAge());
		entity.setEmail(model.getEmail());
		entity.setPassword(model.getPassword());

		List<Role> roles = new ArrayList<>();
		for (UserRole role : model.getRoles()) {
			roles.add(toEntity(role));
		}
		entity.setRoles(roles);

		return entity;
	}

	private UserRole toModel(Role entity) {
		return new UserRole(entity.getId(), entity.getName());
	}

	private Role toEntity(UserRole model) {
		Role entity = new Role();
		entity.setId(model.getId());
		entity.setName(model.getName());
		return entity;
	}
}
