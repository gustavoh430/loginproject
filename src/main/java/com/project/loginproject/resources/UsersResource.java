package com.project.loginproject.resources;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.dto.AuthResponseDTO;
import com.project.loginproject.dto.LoginDto;
import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.dto.UserAccountRequestDTO;
import com.project.loginproject.dto.UserAccountResponseDTO;
import com.project.loginproject.observability.Observability;
import com.project.loginproject.security.JWTGenerator;
import com.project.loginproject.services.exceptions.EmptyFieldsException;
import com.project.loginproject.services.exceptions.ExistingEmailException;

@RestController
@RequestMapping("/login/")
public class UsersResource {

	private final JWTGenerator jwtGenerator;
	private final UsersOperations usersOperations;
	private final AuthenticationManager authenticationManager;

	public UsersResource(AuthenticationManager authenticationManager, UsersOperations usersOperations,
			JWTGenerator jwtGenerator) {
		this.authenticationManager = authenticationManager;
		this.usersOperations = usersOperations;
		this.jwtGenerator = jwtGenerator;
	}

	@PostMapping("signup")
	public ResponseEntity<String> insert(@RequestBody UserAccountRequestDTO obj) {
		return Observability.observe("http.login.signup", () -> {
			if (usersOperations.nonNullFields(obj.getEmail())) {
				throw new EmptyFieldsException("Email");
			} else if (usersOperations.nonNullFields(obj.getName())) {
				throw new EmptyFieldsException("Name");
			} else if (usersOperations.nonNullFields(obj.getAge())) {
				throw new EmptyFieldsException("Age");
			} else if (usersOperations.nonNullFields(obj.getPassword())) {
				throw new EmptyFieldsException("Password");
			}

			if (usersOperations.existsByEmail(obj.getEmail())) {
				throw new ExistingEmailException();
			}

			usersOperations.save(obj.toModel());
			return ResponseEntity.ok().body("User registered successfully");
		});
	}

	@PostMapping("signin")
	public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginDto users) {
		return Observability.observe("http.login.signin", () -> {
			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(users.getEmail(), users.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String token = jwtGenerator.generateToken(authentication);
			return new ResponseEntity<>(new AuthResponseDTO(token), HttpStatus.OK);
		});
	}

	@GetMapping("{email}")
	public ResponseEntity<UserAccountResponseDTO> RequestUsers(@PathVariable String email) {
		return Observability.observe("http.login.find_user",
				() -> ResponseEntity.ok().body(new UserAccountResponseDTO(usersOperations.findByEmail(email))));
	}

	@PostMapping("authorities")
	public ResponseEntity<String> setAuthorities(@RequestBody SetAuthoritiesDTO authorities) {
		return Observability.observe("http.login.set_authorities", () -> {
			usersOperations.setAuthorities(authorities.getEmail(), authorities.getRole());
			return ResponseEntity.ok().body("Authority has been changed successfully");
		});
	}
}
