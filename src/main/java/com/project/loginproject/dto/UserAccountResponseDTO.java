package com.project.loginproject.dto;

import java.util.ArrayList;
import java.util.List;

import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

public class UserAccountResponseDTO {

	private Long id;
	private String name;
	private String age;
	private String email;
	private String password;
	private String passwordConfirm;
	private List<RoleResponseDTO> roles;
	private List<RoleResponseDTO> authorities;

	public UserAccountResponseDTO(UserAccount user) {
		this.id = user.getId();
		this.name = user.getName();
		this.age = user.getAge();
		this.email = user.getEmail();
		this.password = user.getPassword();
		this.passwordConfirm = null;
		this.roles = mapRoles(user.getRoles());
		this.authorities = mapRoles(user.getRoles());
	}

	private List<RoleResponseDTO> mapRoles(List<UserRole> userRoles) {
		List<RoleResponseDTO> result = new ArrayList<>();
		for (UserRole role : userRoles) {
			result.add(new RoleResponseDTO(role));
		}
		return result;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getAge() {
		return age;
	}

	public String getEmail() {
		return email;
	}

	public String getPassword() {
		return password;
	}

	public String getPasswordConfirm() {
		return passwordConfirm;
	}

	public List<RoleResponseDTO> getRoles() {
		return roles;
	}

	public List<RoleResponseDTO> getAuthorities() {
		return authorities;
	}

	public String getUsername() {
		return name;
	}

	public boolean isAccountNonExpired() {
		return true;
	}

	public boolean isAccountNonLocked() {
		return true;
	}

	public boolean isCredentialsNonExpired() {
		return true;
	}

	public boolean isEnabled() {
		return true;
	}

	public static class RoleResponseDTO {

		private Integer id;
		private String name;

		public RoleResponseDTO(UserRole role) {
			this.id = role.getId();
			this.name = role.getName();
		}

		public Integer getId() {
			return id;
		}

		public String getName() {
			return name;
		}

		public String getAuthority() {
			return name;
		}
	}
}
