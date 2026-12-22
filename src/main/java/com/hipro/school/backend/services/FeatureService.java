package com.hipro.school.backend.services;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.hipro.school.backend.entities.SchoolFeatureSetting;
import com.hipro.school.backend.enums.SchoolFeature;
import com.hipro.school.backend.exceptions.SchoolLockedException;
import com.hipro.school.backend.exceptions.FeatureDisabledException;
import com.hipro.school.backend.repositories.SchoolFeatureSettingRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Which features this school has. Kept in memory because it's checked on every request. */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeatureService {

	private final SchoolFeatureSettingRepository repository;

	private volatile Map<SchoolFeature, Boolean> features = Map.of();

	@PostConstruct
	void load() {
		Map<SchoolFeature, Boolean> loaded = new EnumMap<>(SchoolFeature.class);
		for (SchoolFeature feature : SchoolFeature.values()) {
			loaded.put(feature, repository.findById(feature.name()).map(SchoolFeatureSetting::isEnabled)
					.orElse(feature.isDefaultOn()));
		}
		features = loaded;
	}

	public Map<SchoolFeature, Boolean> getAll() {
		return features;
	}

	public boolean isEnabled(SchoolFeature feature) {
		return features.getOrDefault(feature, feature.isDefaultOn());
	}

	public void requireEnabled(SchoolFeature feature) {
		if (!isEnabled(feature)) {
			throw new FeatureDisabledException(feature);
		}
	}

	/** Roles that still sign in when the school has the website only (to edit it). */
	public static final Set<String> WEBSITE_ROLES = Set.of("SUPERADMIN", "ADMIN", "PRINCIPAL");

	public static final String WEBSITE_ONLY_MESSAGE = "This school's plan includes only its website, so the school app is not available. Please contact the school office.";

	/** Without School management only the website's editors may use the app. */
	public void requireAppAccess(String role) {
		if (!WEBSITE_ROLES.contains(role) && !isEnabled(SchoolFeature.MANAGEMENT)) {
			throw new SchoolLockedException(WEBSITE_ONLY_MESSAGE);
		}
	}

	public synchronized void setEnabled(SchoolFeature feature, boolean enabled) {
		repository.save(new SchoolFeatureSetting(feature.name(), enabled));
		load();
		log.info("Feature {} switched {} by the company", feature, enabled ? "on" : "off");
	}
}
