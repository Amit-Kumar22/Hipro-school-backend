package com.hipro.school.backend.exceptions;

/** The company has locked this school (suspended or subscription ended); answered with 423. */
public class SchoolLockedException extends RuntimeException {

	public SchoolLockedException(String message) {
		super(message);
	}
}
