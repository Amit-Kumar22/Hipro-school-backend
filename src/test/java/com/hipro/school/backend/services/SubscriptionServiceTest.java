package com.hipro.school.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hipro.school.backend.dtos.CompanySubscriptionRequest;
import com.hipro.school.backend.entities.SchoolSubscription;
import com.hipro.school.backend.exceptions.SchoolLockedException;
import com.hipro.school.backend.repositories.SchoolSubscriptionRepository;

class SubscriptionServiceTest {

	private final SchoolSubscriptionRepository repository = mock(SchoolSubscriptionRepository.class);
	private final AtomicReference<SchoolSubscription> stored = new AtomicReference<>();
	private final SubscriptionService service = new SubscriptionService(repository);
	private final LocalDate today = LocalDate.now(SubscriptionService.ZONE);

	@BeforeEach
	void setUp() {
		when(repository.findById(SchoolSubscription.ID)).thenAnswer(i -> Optional.ofNullable(stored.get()));
		when(repository.save(any())).thenAnswer(i -> {
			stored.set(i.getArgument(0));
			return i.getArgument(0);
		});
		service.load();
	}

	private SubscriptionService.View set(LocalDate until, boolean suspended, String message) {
		CompanySubscriptionRequest request = new CompanySubscriptionRequest();
		request.setPlanName("Standard");
		request.setValidUntil(until);
		request.setSuspended(suspended);
		request.setMessage(message);
		return service.update(request);
	}

	@Test
	void noSubscriptionMeansNoLimit() {
		assertFalse(service.isLocked());
		assertNull(service.getPublic().endsOn());
	}

	@Test
	void lastDayStillWorksAndTheNextDayLocks() {
		set(today, false, null);
		assertFalse(service.isLocked());
		assertEquals(0L, service.getPublic().daysLeft());
		set(today.minusDays(1), false, null);
		assertTrue(service.isLocked());
		SchoolLockedException e = assertThrows(SchoolLockedException.class, service::requireUnlocked);
		assertTrue(e.getMessage().contains("ended"));
	}

	@Test
	void endDateIsPublicOnlyWhenNear() {
		set(today.plusDays(40), false, null);
		assertNull(service.getPublic().endsOn());
		set(today.plusDays(10), false, null);
		assertEquals(today.plusDays(10), service.getPublic().endsOn());
		assertEquals(10L, service.getPublic().daysLeft());
	}

	@Test
	void suspendLocksWithTheCompanysMessageAndResumeUnlocks() {
		set(null, true, "  Fees pending, call 98xxxx  ");
		assertTrue(service.isLocked());
		assertEquals("Fees pending, call 98xxxx", service.getPublic().message());
		set(null, false, "");
		assertFalse(service.isLocked());
		assertNull(service.get().message());
	}
}
