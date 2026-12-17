package com.hipro.school.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** The company's choice for one feature. No row means the feature's default applies. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "school_feature_settings")
public class SchoolFeatureSetting {

	// Text, not an enum column: new features then never need a schema change.
	@Id
	@Column(name = "feature", length = 40)
	private String feature;

	@Column(name = "enabled", nullable = false)
	private boolean enabled;
}
