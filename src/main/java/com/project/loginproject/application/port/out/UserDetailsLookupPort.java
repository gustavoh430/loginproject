package com.project.loginproject.application.port.out;

import com.project.loginproject.entities.Users;

public interface UserDetailsLookupPort {

	Users findByEmail(String email);
}
