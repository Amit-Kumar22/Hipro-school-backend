package com.hipro.school.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hipro.school.backend.entities.SchoolSubscription;

public interface SchoolSubscriptionRepository extends JpaRepository<SchoolSubscription, Long> {
}
