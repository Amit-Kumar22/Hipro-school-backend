package com.hipro.school.backend.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import lombok.Getter;

/**
 * Modules the company can switch on or off for this school (see CompanyController).
 * Adding a paid feature: add it here with {@code defaultOn = false} and its API paths, then tag its
 * menu item and pages in the frontend's lib/features.ts. It stays locked everywhere until switched on.
 */
@Getter
public enum SchoolFeature {
	FEES("Fees", "Fee structure, student fees, payments and concessions", true, "/v1/fee-structures",
			"/v1/student-fees", "/v1/student-concessions", "/v1/admin/dashboard/fee-overview",
			"/v1/admin/dashboard/revenue-trend"),
	SALARY("Staff salary", "Salary templates and monthly staff salary", true, "/v1/staff-salaries",
			"/v1/staff-salary-templates"),
	TRANSPORT("Transport", "Vehicles, routes, drivers and transport fees", true, "/v1/transport", "/v1/admin/add-driver"),
	TIMETABLE("Time table", "Periods and weekly time table", true, "/v1/weekly-timetables", "/v1/periods",
			"/v1/teacher/time-table"),
	HOMEWORK("Homework", "Homework given by teachers", true, "/v1/home-work"),
	EXAMS("Test & exam", "Exams, questions, tests and results", true, "/v1/exams", "/v1/exam-questions",
			"/v1/exam-results", "/v1/questions", "/v1/test-exam"),
	COMMUNICATION("Communication", "Chat between school, teachers and students", true, "/v1/conversations", "/v1/chat"),
	NOTICES("Notice board", "Notices for students, parents and staff", true, "/v1/notice-boards",
			"/v1/admin/dashboard/recent-notices"),
	DOCUMENTS("Documents", "Personal documents of students and staff", true, "/v1/documents"),
	BRANCHES("Branches", "More than one campus, each with its own check-in location", true, "/v1/branches"),
	AI_ASSISTANT("AI assistant", "Ask questions about school data in plain language", true, "/v1/ai"),
	CHATBOT("Chatbot", "Question and answer chatbot", true, "/v1/chatbot", "/v1/free/search"),
	/**
	 * The school app itself. Off = website only: just the Admin and Principal can sign in, to edit the
	 * website. Last in the list so the more specific features above win for shared paths.
	 */
	MANAGEMENT("School management", "Admission, students, teachers, classes and attendance; off = website only", true,
			"/v1/student", "/v1/student-class-sections", "/v1/student-subject-section-mapping", "/v1/student-leaves",
			"/v1/teacher", "/v1/class", "/v1/class-subjects", "/v1/subject", "/v1/api/attendance",
			"/v1/staff-permissions", "/v1/holiday", "/v1/parent/dashboard", "/v1/admin/dashboard/class-stats");

	private final String label;
	private final String description;
	/** Used until the company sets this feature for the school. */
	private final boolean defaultOn;
	private final List<String> paths;

	SchoolFeature(String label, String description, boolean defaultOn, String... paths) {
		this.label = label;
		this.description = description;
		this.defaultOn = defaultOn;
		this.paths = List.of(paths);
	}

	/** The feature an API path belongs to; empty for core modules, which can't be switched off. */
	public static Optional<SchoolFeature> forPath(String path) {
		return Arrays.stream(values())
				.filter(f -> f.paths.stream().anyMatch(p -> path.equals(p) || path.startsWith(p + "/"))).findFirst();
	}
}
