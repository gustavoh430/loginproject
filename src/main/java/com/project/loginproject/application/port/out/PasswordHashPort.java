package com.project.loginproject.application.port.out;

public interface PasswordHashPort {

	String encode(String rawPassword);
}
