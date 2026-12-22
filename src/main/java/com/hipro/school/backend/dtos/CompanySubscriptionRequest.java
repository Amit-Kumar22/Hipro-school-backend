package com.hipro.school.backend.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompanySubscriptionRequest {

	@Size(max = 60)
	private String planName;

	/** Last day the school may use the app; null means no end date. */
	private LocalDate validUntil;

	private boolean suspended;

	@Size(max = 500)
	private String message;
}
