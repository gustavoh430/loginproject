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
		return Observability.observe("persistence.find_user_by_email",
				() -> toModel(usersRepository.findByEmail(email)));
	}

	@Override
	public UserAccount findByPassword(String password) {
		return Observability.observe("persistence.find_user_by_password",
				() -> toModel(usersRepository.findByPassword(password)));
	}

	@Override
	public Boolean existsByEmail(String email) {
		return Observability.observe("persistence.exists_by_email",
				() -> usersRepository.existsByEmail(email));
	}

	@Override
	public Optional<UserRole> findRoleByName(String name) {
		return Observability.observe("persistence.find_role_by_name",
				() -> rolesRepository.findByName(name).map(this::toModel));
	}

	@Override
	public UserAccount save(UserAccount user) {
		return Observability.observe("persistence.save_user", () -> {
			Users entity = new Users();
			entity.setId(user.getId());
			entity.setName(user.getName());
			entity.setAge(user.getAge());
			entity.setEmail(user.getEmail());
			entity.setPassword(user.getPassword());

			List<Role> roles = new ArrayList<>();
			for (UserRole role : user.getRoles()) {
				Role persistedRole = rolesRepository.findByName(role.getName())
						.orElseThrow(() -> new IllegalArgumentException("Role does not exist: " + role.getName()));
				roles.add(persistedRole);
			}
			entity.setRoles(roles);

			return toModel(usersRepository.save(entity));
		});
	}

	@Override
	public UserRole saveRole(UserRole role) {
		return Observability.observe("persistence.save_role", () -> {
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

		List<UserRole> roles = entity.getRoles() == null
				? new ArrayList<>()
				: entity.getRoles().stream().map(this::toModel).toList();

		return new UserAccount(entity.getId(), entity.getName(), entity.getAge(), entity.getEmail(),
				entity.getPassword(), roles);
	}

	private UserRole toModel(Role role) {
		return new UserRole(role.getId(), role.getName());
	}
}
