package com.project.loginproject.adapters.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
	@Transactional(readOnly = true)
	public UserAccount findByEmail(String email) {
		return Observability.observe("persistence.user.find_by_email",
				() -> toModel(usersRepository.findByEmail(email)));
	}

	@Override
	@Transactional(readOnly = true)
	public UserAccount findByPassword(String password) {
		return Observability.observe("persistence.user.find_by_password",
				() -> toModel(usersRepository.findByPassword(password)));
	}

	@Override
	@Transactional(readOnly = true)
	public Boolean existsByEmail(String email) {
		return Observability.observe("persistence.user.exists_by_email",
				() -> usersRepository.existsByEmail(email));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserRole> findRoleByName(String name) {
		return Observability.observe("persistence.role.find_by_name",
				() -> rolesRepository.findByName(name).map(this::toModel));
	}

	@Override
	@Transactional
	public UserAccount save(UserAccount user) {
		return Observability.observe("persistence.user.save",
				() -> toModel(usersRepository.save(toEntity(user))));
	}

	@Override
	@Transactional
	public UserRole saveRole(UserRole role) {
		return Observability.observe("persistence.role.save", () -> {
			Role entity = new Role();
			entity.setId(role.getId());
			entity.setName(role.getName());
			return toModel(rolesRepository.save(entity));
		});
	}

	private UserAccount toModel(Users entity) {
		if (entity == null) {
			return null;
		}

		List<UserRole> roles = entity.getRoles().stream()
				.map(this::toModel)
				.collect(Collectors.toList());
		return new UserAccount(entity.getId(), entity.getName(), entity.getAge(), entity.getEmail(),
				entity.getPassword(), roles);
	}

	private UserRole toModel(Role entity) {
		return new UserRole(entity.getId(), entity.getName());
	}

	private Users toEntity(UserAccount user) {
		Users entity = new Users();
		entity.setId(user.getId());
		entity.setName(user.getName());
		entity.setAge(user.getAge());
		entity.setEmail(user.getEmail());
		entity.setPassword(user.getPassword());

		List<Role> roles = user.getRoles().stream()
				.map(role -> rolesRepository.findByName(role.getName()).orElseGet(() -> {
					Role newRole = new Role();
					newRole.setId(role.getId());
					newRole.setName(role.getName());
					return newRole;
				}))
				.collect(Collectors.toList());
		entity.setRoles(roles);
		return entity;
	}
}
