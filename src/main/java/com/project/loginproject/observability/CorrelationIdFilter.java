package com.project.loginproject.observability;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

	private static final String CORRELATION_ID = "correlation_id";
	private static final String RESPONSE_HEADER = "X-Correlation-ID";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String correlationId = UUID.randomUUID().toString();
		MDC.put(CORRELATION_ID, correlationId);
		response.setHeader(RESPONSE_HEADER, correlationId);
		try {
			chain.doFilter(request, response);
		} finally {
			MDC.remove(CORRELATION_ID);
		}
	}
}
