package com.hipro.school.backend.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import com.hipro.school.backend.dtos.CompanySubscriptionRequest;
import com.hipro.school.backend.entities.SchoolSubscription;
import com.hipro.school.backend.exceptions.SchoolLockedException;
import com.hipro.school.backend.repositories.SchoolSubscriptionRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * The school's subscription as the company set it. The school checks the end date itself,
 * so it locks on time even when the company panel can't reach it. Kept in memory because
 * it's checked on every request.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

	static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
	/** Admins are warned this many days before the end date. */
	static final int WARN_DAYS = 15;

	private final SchoolSubscriptionRepository repository;

	private volatile SchoolSubscription current = new SchoolSubscription();

	public record View(String planName, LocalDate validUntil, boolean suspended, String message, boolean locked,
			Long daysLeft) {
	}

	/** What everyone may know: whether it is locked, why, and the end date once it is near. */
	public record PublicView(boolean locked, String message, LocalDate endsOn, Long daysLeft) {
	}

	@PostConstruct
	void load() {
		current = repository.findById(SchoolSubscription.ID).orElseGet(SchoolSubscription::new);
	}

	public View get() {
		SchoolSubscription s = current;
		return new View(s.getPlanName(), s.getValidUntil(), s.isSuspended(), s.getMessage(), isLocked(), daysLeft(s));
	}

	public PublicView getPublic() {
		SchoolSubscription s = current;
		Long days = daysLeft(s);
		boolean near = days != null && days <= WARN_DAYS;
		return new PublicView(isLocked(), isLocked() ? lockMessage() : null, near ? s.getValidUntil() : null,
				near ? days : null);
	}

	public synchronized View update(CompanySubscriptionRequest request) {
		SchoolSubscription s = repository.findById(SchoolSubscription.ID).orElseGet(SchoolSubscription::new);
		s.setPlanName(blankToNull(request.getPlanName()));
		s.setValidUntil(request.getValidUntil());
		s.setSuspended(request.isSuspended());
		s.setMessage(blankToNull(request.getMessage()));
		s.setUpdatedAt(LocalDateTime.now(ZONE));
		repository.save(s);
		load();
		log.info("Subscription set by the company: plan={}, until={}, suspended={}", s.getPlanName(), s.getValidUntil(),
				s.isSuspended());
		return get();
	}

	public boolean isLocked() {
		SchoolSubscription s = current;
		return s.isSuspended() || (s.getValidUntil() != null && LocalDate.now(ZONE).isAfter(s.getValidUntil()));
	}

	public void requireUnlocked() {
		if (isLocked()) {
			throw new SchoolLockedException(lockMessage());
		}
	}

	private String lockMessage() {
		SchoolSubscription s = current;
		if (s.getMessage() != null) {
			return s.getMessage();
		}
		return s.isSuspended() ? "This school's account has been paused. Please contact the school office."
				: "This school's subscription has ended. Please contact the school office.";
	}

	private static Long daysLeft(SchoolSubscription s) {
		return s.getValidUntil() == null ? null : ChronoUnit.DAYS.between(LocalDate.now(ZONE), s.getValidUntil());
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
