package com.hipro.school.backend.dtos;

import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Only the name is required. A branch without a location is kept but can't be used for check-in yet. */
@Data
public class BranchRequest {

	@NotBlank(message = "Branch name is required")
	@Size(max = 100, message = "Branch name must not exceed 100 characters")
	private String name;

	@Size(max = 500, message = "Address must not exceed 500 characters")
	private String address;

	@DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
	@DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
	private Double latitude;

	@DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
	@DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
	private Double longitude;

	@Positive(message = "Allowed radius must be more than 0")
	private Double allowedRadiusMeters;

	private Boolean active;

	/** User ids of the teachers who work at this branch. Null leaves the current mapping unchanged. */
	private List<Long> teacherUserIds;

	/** Classes held at this branch. Null leaves the current mapping unchanged. */
	private List<Long> classIds;
}
