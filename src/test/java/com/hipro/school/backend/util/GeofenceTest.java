package com.hipro.school.backend.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class GeofenceTest {

	// About 1.1 km apart (0.01 degrees of latitude).
	private final Geofence main = Geofence.of("Main", 25.60, 85.10, 200.0);
	private final Geofence second = Geofence.of("Second", 25.61, 85.10, 200.0);

	@Test
	void matchesWhicheverAssignedBranchThePersonIsAt() {
		Geofence.Match match = Geofence.match(List.of(main, second), 25.6101, 85.10);
		assertTrue(match.inside());
		assertEquals("Second", match.place().name());
	}

	@Test
	void rejectsABranchThatIsNotAssigned() {
		Geofence.Match match = Geofence.match(List.of(main), 25.61, 85.10);
		assertFalse(match.inside());
		assertEquals(1112, match.distanceMeters(), 2);
	}

	@Test
	void prefersABranchThePersonIsInsideOverANearerOneTheyAreOutside() {
		Geofence small = Geofence.of("Small", 25.60, 85.10, 50.0);
		Geofence wide = Geofence.of("Wide", 25.61, 85.10, 1100.0);
		assertEquals("Wide", Geofence.match(List.of(small, wide), 25.601, 85.10).place().name());
	}

	@Test
	void placeWithoutLocationIsUnusableAndMissingRadiusGetsTheDefault() {
		assertNull(Geofence.of("No location", null, null, 200.0));
		assertEquals(Geofence.DEFAULT_RADIUS_METERS, Geofence.of("Main", 25.6, 85.1, null).radiusMeters());
	}
}
