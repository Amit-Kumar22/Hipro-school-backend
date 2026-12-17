package com.hipro.school.backend.entities;

import com.hipro.school.backend.enums.WebsiteInfoCategory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One entry of a simple public-site list: academic programs, activities,
 * admission steps/documents/notes, timings and uniform. Every text field is
 * optional; the category decides which ones the site shows.
 */
@Entity
@Table(name = "website_info_items", indexes = { @Index(name = "idx_website_info_category", columnList = "category") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteInfoItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", unique = true, nullable = false)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, columnDefinition = "varchar(40)")
	private WebsiteInfoCategory category;

	@Column(length = 255)
	private String title;

	@Column(length = 150)
	private String subtitle;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(length = 50)
	private String icon;

	@Column(nullable = false)
	@Builder.Default
	private Integer displayOrder = 0;

	@Column(nullable = false)
	@Builder.Default
	private Boolean active = true;
}
