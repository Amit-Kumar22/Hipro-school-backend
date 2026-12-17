package com.hipro.school.backend.exceptions;

import com.hipro.school.backend.enums.SchoolFeature;

public class FeatureDisabledException extends RuntimeException {

	public FeatureDisabledException(SchoolFeature feature) {
		super(feature.getLabel() + " is not included in your school's plan.");
	}
}
