package com.hipro.school.backend.util;

import java.util.Comparator;
import java.util.List;

/** A place where attendance may be marked: a centre point and the radius allowed around it. */
public record Geofence(String name, double latitude, double longitude, double radiusMeters) {

	public static final double DEFAULT_RADIUS_METERS = 200;

	/** Where a position stands relative to the place it was matched with. */
	public record Match(Geofence place, double distanceMeters) {
		public boolean inside() {
			return distanceMeters <= place.radiusMeters();
		}
	}

	/** Null when the place has no usable location yet. */
	public static Geofence of(String name, Double latitude, Double longitude, Double radiusMeters) {
		if (latitude == null || longitude == null) {
			return null;
		}
		double radius = radiusMeters == null || radiusMeters <= 0 ? DEFAULT_RADIUS_METERS : radiusMeters;
		return new Geofence(name, latitude, longitude, radius);
	}

	/**
	 * The nearest place the position is inside of; when it's outside all of them, the one whose
	 * boundary is closest, so the message can say how far off it is. Places must not be empty.
	 */
	public static Match match(List<Geofence> places, double latitude, double longitude) {
		return places.stream().map(p -> new Match(p, p.distanceTo(latitude, longitude)))
				.min(Comparator.comparing((Match m) -> !m.inside())
						.thenComparing(m -> m.inside() ? m.distanceMeters() : m.distanceMeters() - m.place().radiusMeters()))
				.orElseThrow();
	}

	private double distanceTo(double lat, double lon) {
		final int earthRadiusMeters = 6371000;
		double dLat = Math.toRadians(lat - latitude);
		double dLon = Math.toRadians(lon - longitude);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(latitude))
				* Math.cos(Math.toRadians(lat)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
		double meters = earthRadiusMeters * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return Math.round(meters * 100.0) / 100.0;
	}
}
