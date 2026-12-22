package com.hipro.school.backend.exceptions;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

	// handle specific exceptions
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorDetails> handleResourceNotFoundException(ResourceNotFoundException exception,
			WebRequest webRequest) {
		ErrorDetails errorDetails = new ErrorDetails(new Date(), exception.getMessage(),
				webRequest.getDescription(false));
		return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(FeatureDisabledException.class)
	public ResponseEntity<ErrorDetails> handleFeatureDisabled(FeatureDisabledException ex, WebRequest webRequest) {
		return new ResponseEntity<>(new ErrorDetails(new Date(), ex.getMessage(), webRequest.getDescription(false)),
				HttpStatus.FORBIDDEN);
	}

	@ExceptionHandler(SchoolLockedException.class)
	public ResponseEntity<ErrorDetails> handleSchoolLocked(SchoolLockedException ex, WebRequest webRequest) {
		return new ResponseEntity<>(new ErrorDetails(new Date(), ex.getMessage(), webRequest.getDescription(false)),
				HttpStatus.LOCKED);
	}

	@ExceptionHandler(ServiceException.class)
	public ResponseEntity<Object> handleConflictException(ServiceException ex, WebRequest webRequest) {
		ErrorDetails errorDetails = new ErrorDetails(new Date(), ex.getMessage(), webRequest.getDescription(false));
		return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
	}

	// APIS End points not found exception handler
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ErrorDetails> handleNoHandlerFoundException(NoHandlerFoundException ex,
			WebRequest webRequest) {
		ErrorDetails errorDetails = new ErrorDetails(new Date(), "Endpoint not found",
				webRequest.getDescription(false));
		return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler({ BadCredentialsException.class, DisabledException.class, LockedException.class })
	public ResponseEntity<ErrorDetails> handleBadCredentials(Exception ex, WebRequest webRequest) {
		String message = ex instanceof BadCredentialsException ? "Invalid email or password."
				: "This account is disabled. Please contact the school admin.";
		return new ResponseEntity<>(new ErrorDetails(new Date(), message, webRequest.getDescription(false)),
				HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorDetails> handleAccessDeniedException(AccessDeniedException ex, WebRequest webRequest) {
		 log.info("AccessDeniedException caught: ", ex);
		ErrorDetails errorResponse = new ErrorDetails(new Date(),
				"Access denied. You do not have permission to access this resource.", webRequest.getDescription(false));
		return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
	}

	@ExceptionHandler(ExpiredJwtException.class)
	public ResponseEntity<ErrorDetails> handleExpiredJwtException(ExpiredJwtException ex, WebRequest webRequest) {
		// Log the exception
		System.out.println("============>     ExpiredJwtException caught: " + ex.getMessage());

		ErrorDetails errorResponse = new ErrorDetails(new Date(), "JWT token has expired",
				HttpStatus.UNAUTHORIZED.value() + "");
		return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
	}

	// global exceptions
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDetails> handleGlobalException(Exception exception, WebRequest webRequest) {
		ErrorDetails errorDetails = new ErrorDetails(new Date(), exception.getMessage(),
				webRequest.getDescription(false));
		return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> notValid(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, Object> result = new HashMap<>();
		List<String> errors = ex.getAllErrors().stream().map(ObjectError::getDefaultMessage)
				.collect(Collectors.toList());
		// Return one error message at a time
		errors.stream().findFirst().ifPresent(firstError -> {
			result.put("message", firstError);
			result.put("statusCode", HttpStatus.BAD_REQUEST.value());
			result.put("timeStamp", LocalDateTime.now());
		});
		return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
	}

}