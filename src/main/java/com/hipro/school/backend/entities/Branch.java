package com.hipro.school.backend.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One campus of the school, with its own attendance geofence. Teachers and classes are mapped
 * to one or more branches; anyone not mapped falls back to the main school location.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "school_branches")
public class Branch extends BaseEntity {

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "address", length = 500)
	private String address;

	@Column(name = "latitude")
	private Double latitude;

	@Column(name = "longitude")
	private Double longitude;

	@Column(name = "allowed_radius_meters")
	private Double allowedRadiusMeters;

	@ManyToMany
	@JoinTable(name = "branch_teachers", joinColumns = @JoinColumn(name = "branch_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
	private List<User> teachers = new ArrayList<>();

	@ManyToMany
	@JoinTable(name = "branch_classes", joinColumns = @JoinColumn(name = "branch_id"), inverseJoinColumns = @JoinColumn(name = "class_id"))
	private List<SchoolClass> classes = new ArrayList<>();
}
