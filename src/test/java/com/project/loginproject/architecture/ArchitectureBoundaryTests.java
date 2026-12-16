package com.project.loginproject.architecture;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import com.project.loginproject.adapters.out.persistence.JpaUserPersistenceAdapter;
import com.project.loginproject.adapters.out.security.SpringPasswordHashAdapter;
import com.project.loginproject.application.port.out.PasswordHashPort;
import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;

class ArchitectureBoundaryTests {

	private static final List<String> FORBIDDEN_IMPORTS = List.of(
			"org.springframework",
			"jakarta.persistence",
			"jakarta.servlet",
			"javax.persistence");

	@Test
	@DisplayName("T-11 domain e application não importam frameworks proibidos")
	void T11_corePackagesDoNotImportFrameworks() throws IOException {
		List<Path> packagePaths = List.of(
				Path.of("src/main/java/com/project/loginproject/domain"),
				Path.of("src/main/java/com/project/loginproject/application"));

		for (Path packagePath : packagePaths) {
			assertTrue(Files.exists(packagePath), () -> "Pacote ausente: " + packagePath);
			try (Stream<Path> files = Files.walk(packagePath)) {
				for (Path file : (Iterable<Path>) files
						.filter(path -> path.toString().endsWith(".java"))::iterator) {
					String source = Files.readString(file);
					for (String forbiddenImport : FORBIDDEN_IMPORTS) {
						assertFalse(source.contains("import " + forbiddenImport),
								() -> file + " importa " + forbiddenImport);
					}
				}
			}
		}
	}

	@Test
	@DisplayName("T-19 domínio não importa entidades")
	void T19_domainDoesNotImportEntities() throws IOException {
		Path domainPath = Path.of("src/main/java/com/project/loginproject/domain");
		try (Stream<Path> files = Files.walk(domainPath)) {
			for (Path file : (Iterable<Path>) files
					.filter(path -> path.toString().endsWith(".java"))::iterator) {
				assertFalse(Files.readString(file).contains("com.project.loginproject.entities"),
						() -> file + " referencia entidades");
			}
		}
	}

	@Test
	@DisplayName("T-19 caso de uso depende de portas e adaptadores implementam seus contratos")
	void T19_useCaseAndAdaptersUsePorts() throws IOException {
		String useCase = Files.readString(Path.of(
				"src/main/java/com/project/loginproject/application/usecase/UsersUseCase.java"));
		String persistenceAdapter = Files.readString(Path.of(
				"src/main/java/com/project/loginproject/adapters/out/persistence/JpaUserPersistenceAdapter.java"));
		String passwordAdapter = Files.readString(Path.of(
				"src/main/java/com/project/loginproject/adapters/out/security/SpringPasswordHashAdapter.java"));

		assertTrue(useCase.contains("UserPersistencePort"));
		assertTrue(useCase.contains("PasswordHashPort"));
		assertFalse(useCase.contains("PasswordEncoder"));
		assertTrue(persistenceAdapter.contains("implements UserPersistencePort, UserDetailsLookupPort"));
		assertTrue(passwordAdapter.contains("implements PasswordHashPort"));
	}

	@Test
	@DisplayName("T-19 adaptadores implementam portas e entidades não são modelos de domínio")
	void T19_adaptersImplementPortsAndEntitiesAreSeparate() {
		assertTrue(UserPersistencePort.class.isAssignableFrom(JpaUserPersistenceAdapter.class));
		assertTrue(UserDetailsLookupPort.class.isAssignableFrom(JpaUserPersistenceAdapter.class));
		assertTrue(PasswordHashPort.class.isAssignableFrom(SpringPasswordHashAdapter.class));
		assertFalse(UserAccount.class.isAssignableFrom(Users.class));
		assertFalse(GrantedAuthority.class.isAssignableFrom(Role.class));
	}
}
