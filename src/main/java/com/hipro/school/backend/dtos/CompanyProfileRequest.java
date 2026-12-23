package com.hipro.school.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** The school's own details, set by the company when it creates the school. */
@Data
public class CompanyProfileRequest {

	@NotBlank(message = "School name is required")
	@Size(max = 150, message = "School name must not exceed 150 characters")
	private String schoolName;

	/** Used for the logins the school creates (name@domain); empty keeps the current one. */
	@Pattern(regexp = "^$|^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+$", message = "Enter a domain like abcschool.org")
	@Size(max = 100)
	private String emailDomain;
}
