package com.hipro.school.backend.enums;

/**
 * Which public-site list a {@link com.hipro.school.backend.entities.WebsiteInfoItem} belongs to.
 * Stored as plain text (not a MySQL ENUM), so adding a value here needs no schema change.
 */
public enum WebsiteInfoCategory {

	/** Academic program card: title, subtitle (grades), description. */
	PROGRAM,
	/** Co-scholastic activity: title, description. */
	ACTIVITY,
	/** Admission process step: title, description. */
	ADMISSION_STEP,
	/** Document required at admission: title. */
	ADMISSION_DOCUMENT,
	/** Important admission note: title. */
	ADMISSION_NOTE,
	/** School timing: title (label), description (value). */
	TIMING,
	/** School uniform: title (label), description (value). */
	UNIFORM
}
