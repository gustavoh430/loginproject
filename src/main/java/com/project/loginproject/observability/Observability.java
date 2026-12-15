package com.project.loginproject.observability;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;

public final class Observability {

	private static final Logger LOGGER = LoggerFactory.getLogger(Observability.class);
	private static final String INSTRUMENTATION_NAME = "com.project.loginproject";
	private static final AttributeKey<String> OPERATION = AttributeKey.stringKey("operation");
	private static final AttributeKey<String> OUTCOME = AttributeKey.stringKey("outcome");

	private Observability() {
	}

	public static <T> T observe(String operation, Supplier<T> action) {
		var meter = GlobalOpenTelemetry.getMeter(INSTRUMENTATION_NAME);
		var counter = meter.counterBuilder("loginproject.operations").build();
		var duration = meter.histogramBuilder("loginproject.operation.duration")
				.setUnit("ms")
				.build();
		Span span = GlobalOpenTelemetry.getTracer(INSTRUMENTATION_NAME)
				.spanBuilder(operation)
				.startSpan();
		long startedAt = System.nanoTime();
		String outcome = "success";

		try {
			span.setAttribute(OPERATION, operation);
			return action.get();
		} catch (RuntimeException | Error exception) {
			outcome = "error";
			span.setStatus(StatusCode.ERROR);
			throw exception;
		} finally {
			long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
			span.setAttribute(OUTCOME, outcome);
			counter.add(1, io.opentelemetry.api.common.Attributes.of(OPERATION, operation, OUTCOME, outcome));
			duration.record(elapsedMillis,
					io.opentelemetry.api.common.Attributes.of(OPERATION, operation, OUTCOME, outcome));
			LOGGER.info("event=operation_completed operation={} outcome={} correlation_id={}",
					operation, outcome, correlationId());
			span.end();
		}
	}

	public static void observe(String operation, Runnable action) {
		observe(operation, () -> {
			action.run();
			return null;
		});
	}

	private static String correlationId() {
		String correlationId = MDC.get("correlation_id");
		return correlationId == null ? "none" : correlationId;
	}
}
