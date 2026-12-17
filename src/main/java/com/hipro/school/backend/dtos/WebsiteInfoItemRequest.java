package com.hipro.school.backend.dtos;

import com.hipro.school.backend.enums.WebsiteInfoCategory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WebsiteInfoItemRequest {

	@NotNull(message = "Category is required")
	private WebsiteInfoCategory category;

	@Size(max = 255, message = "Title must not exceed 255 characters")
	private String title;

	@Size(max = 150, message = "Subtitle must not exceed 150 characters")
	private String subtitle;

	private String description;

	@Size(max = 50, message = "Icon must not exceed 50 characters")
	private String icon;

	private Integer displayOrder;

	private Boolean active;
}
