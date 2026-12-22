package com.hipro.school.backend.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** What the company set for this school's subscription. One row; none means no limit. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "school_subscription")
public class SchoolSubscription {

	public static final long ID = 1L;

	@Id
	private Long id = ID;

	@Column(name = "plan_name", length = 60)
	private String planName;

	/** Last day the school may use the app; null means no end date. */
	@Column(name = "valid_until")
	private LocalDate validUntil;

	@Column(name = "suspended", nullable = false)
	private boolean suspended;

	/** Shown to the school's users while it is locked. */
	@Column(name = "message", length = 500)
	private String message;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
}
