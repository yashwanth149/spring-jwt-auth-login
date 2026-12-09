package com.authforge.exceptionHandle;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandlerVO {

	private ResponseEntity<Map<String, Object>> buildErrorHelper(int statusCode, String errorMessage) {
		return ResponseEntity.status(statusCode)
				.body(Map.of("status", statusCode, "error", HttpStatus.valueOf(statusCode).getReasonPhrase(), "message",
						errorMessage, "timeStamp", LocalDateTime.now().toString()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleException(Exception exception) {
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		int statusCode = status.value();
		return buildErrorHelper(statusCode, exception.getMessage());
	}

	@ExceptionHandler(UsernameNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleUserNotForundException(
			UsernameNotFoundException userNotFoundException) {
		HttpStatus status = HttpStatus.FORBIDDEN;
		int statusCode = status.value();
		return buildErrorHelper(statusCode, userNotFoundException.getMessage());
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNoResourceFoundException(
			NoResourceFoundException resourceNotFoundException) {
		HttpStatus status = HttpStatus.NOT_FOUND;
		int statusCode = status.value();
		return buildErrorHelper(statusCode, resourceNotFoundException.getMessage());
	}

}
