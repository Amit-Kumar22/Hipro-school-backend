package com.hipro.school.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hipro.school.backend.entities.SchoolFeatureSetting;

public interface SchoolFeatureSettingRepository extends JpaRepository<SchoolFeatureSetting, String> {
}
