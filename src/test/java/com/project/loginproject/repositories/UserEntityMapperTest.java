package com.project.loginproject.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.project.loginproject.domain.Role;
import com.project.loginproject.domain.Users;

class UserEntityMapperTest {

	private final UserEntityMapper mapper = new UserEntityMapper();
	private final RoleEntityMapper roleMapper = new RoleEntityMapper();

	@Test
	@DisplayName("CA-01.1 - o mapeador separa a entidade JPA do modelo de domínio")
	void converteUsuarioParaDominio() {
		com.project.loginproject.entities.Users entity =
				new com.project.loginproject.entities.Users();
		entity.setId(10L);
		entity.setName("Usuario");
		entity.setAge("34");
		entity.setEmail("user@example.com");
		entity.setPassword("hash");
		entity.setRoles(java.util.List.of(
				new com.project.loginproject.entities.Role(2, "USER")));

		Users domain = mapper.toDomain(entity);

		assertEquals(10L, domain.getId());
		assertEquals("Usuario", domain.getName());
		assertEquals("34", domain.getAge());
		assertEquals("user@example.com", domain.getEmail());
		assertEquals("hash", domain.getPassword());
		assertEquals("USER", domain.getRoles().get(0).getName());
	}

	@Test
	@DisplayName("CA-01.1 - o mapeador converte o domínio integralmente para persistência")
	void converteUsuarioParaEntidade() {
		Users domain = new Users();
		domain.setId(10L);
		domain.setName("Usuario");
		domain.setAge("34");
		domain.setEmail("user@example.com");
		domain.setPassword("hash");
		domain.setRoles(java.util.List.of(new Role(2, "USER")));

		com.project.loginproject.entities.Users entity = mapper.toEntity(domain);

		assertEquals(10L, entity.getId());
		assertEquals("Usuario", entity.getName());
		assertEquals("34", entity.getAge());
		assertEquals("user@example.com", entity.getEmail());
		assertEquals("hash", entity.getPassword());
		assertEquals("USER", entity.getRoles().get(0).getName());
	}

	@Test
	@DisplayName("CA-02.1 - conversão integral de perfil mantém dados existentes")
	void convertePerfilIntegralmente() {
		com.project.loginproject.entities.Role entity =
				new com.project.loginproject.entities.Role(1, "ADMIN");

		Role domain = roleMapper.toDomain(entity);
		com.project.loginproject.entities.Role converted = roleMapper.toEntity(domain);

		assertEquals(1, converted.getId());
		assertEquals("ADMIN", converted.getName());
	}

	@Test
	@DisplayName("CA-02.3 - entidade nula não altera o comportamento")
	void entidadeNulaMantida() {
		assertNull(mapper.toDomain(null));
		assertNull(mapper.toEntity(null));
		assertNull(roleMapper.toDomain(null));
		assertNull(roleMapper.toEntity(null));
	}
}
