package com.hipro.school.backend.config;

import static com.hipro.school.backend.entities.Role.ADMIN;
import static com.hipro.school.backend.enums.AccessAttributeName.EXAM;
import static com.hipro.school.backend.enums.AccessAttributeName.FEE_STRUCTURE;
import static com.hipro.school.backend.enums.AccessAttributeName.NOTICE;
import static com.hipro.school.backend.enums.AccessAttributeName.PAYMENT;
import static com.hipro.school.backend.enums.AccessAttributeName.STUDENT;
import static com.hipro.school.backend.enums.AccessAttributeName.STUDENT_FEE;
import static com.hipro.school.backend.enums.AccessAttributeName.TIMETABLE;
import static com.hipro.school.backend.enums.Permission.ADMIN_CREATE;
import static com.hipro.school.backend.enums.Permission.ADMIN_DELETE;
import static com.hipro.school.backend.enums.Permission.ADMIN_READ;
import static com.hipro.school.backend.enums.Permission.ADMIN_UPDATE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_CREATE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_DELETE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_READ;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_UPDATE;
import static com.hipro.school.backend.security.AccessGuard.Action.READ;
import static com.hipro.school.backend.security.AccessGuard.Action.UPDATE;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import com.hipro.school.backend.security.AccessGuard;
import com.hipro.school.backend.security.AccessGuard.Action;
import com.hipro.school.backend.security.CompanyKeyFilter;
import com.hipro.school.backend.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

	private static final String[] SCHOOL_ADMINS = { "SUPERADMIN", "ADMIN", "PRINCIPAL" };
	private static final String[] TEACHING_STAFF = { "SUPERADMIN", "ADMIN", "PRINCIPAL", "TEACHER" };

	/** Every method — only school admins use these. */
	private static final String[] SCHOOL_ADMIN_ONLY = { "/v1/admin/**", "/v1/staff-permissions/**",
			"/v1/access-attribute/**", "/v1/staff-salary-templates/**", "/v1/school-leads/**",
			"/v1/branches/**", "/v1/ai/**", "/v1/transport/**", "/v1/documentation/**", "/v1/home-work/admin",
			"/v1/student-subject-section-mapping/admin", "/v1/api/attendance/date/**" };

	/** Changes need a school admin; reads stay open to signed-in users (the site, panels and dashboards read them). */
	private static final String[] SCHOOL_ADMIN_WRITES = { "/v1/website-*/**", "/v1/about-us/**", "/v1/colour-theme/**",
			"/v1/youtube-testimonial/**", "/v1/school/**", "/v1/class/**", "/v1/subject/**", "/v1/class-subjects/**",
			"/v1/holiday/**", "/v1/student-subject-section-mapping/**", "/v1/chatbot/**" };

	/** Every method — the teachers' own screens. */
	private static final String[] TEACHING_STAFF_ONLY = { "/v1/teacher/**", "/v1/home-work/**",
			"/v1/weekly-timetables/teacher", "/v1/api/attendance/student-check-in" };

	private static final String[] WHITE_LIST_URL = { "/v1/auth/**", "/v2/api-docs","/v1/free/**", "/v3/api-docs","/api/upload/**","/health",
			"/v1/website-content/**", "/v3/api-docs/**", "/swagger-resources", "/swagger-resources/**", "/configuration/ui",
			"/configuration/security", "/swagger-ui/**", "/webjars/**", "/swagger-ui.html", "/ws", "/ws/**", "/uploads/**" };
	
	private final JwtAuthenticationFilter jwtAuthFilter;

	private final CompanyKeyFilter companyKeyFilter;
	
	private final AuthenticationProvider authenticationProvider;

	private final AccessGuard access;
	
	private final LogoutHandler logoutHandler;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.cors(Customizer.withDefaults()).csrf(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(req -> req.requestMatchers(WHITE_LIST_URL).permitAll()
						.requestMatchers("/v1/company/**").hasRole(CompanyKeyFilter.ROLE)
						.requestMatchers("/api/v1/management/**").hasAnyRole(ADMIN.name())
						.requestMatchers(GET, "/v1/management/**")
						.hasAnyAuthority(ADMIN_READ.name(), SUPERADMIN_READ.name())
						.requestMatchers(POST, "/v1/management/**")
						.hasAnyAuthority(ADMIN_CREATE.name(),SUPERADMIN_CREATE.name())
						.requestMatchers(PUT, "/v1/management/**")
						.hasAnyAuthority(ADMIN_UPDATE.name(), SUPERADMIN_UPDATE.name())
						.requestMatchers(DELETE, "/v1/management/**")
						.hasAnyAuthority(ADMIN_DELETE.name(), SUPERADMIN_DELETE.name())
						//.requestMatchers(POST, "/v1/ai/search")
						//.hasAnyAuthority(ADMIN_READ.name(), SUPERADMIN_READ.name())
						// School management: Super Admin, Admin and Principal only.
						.requestMatchers(GET, "/v1/transport/routes/my-routes").hasAnyRole("SUPERADMIN", "ADMIN", "PRINCIPAL", "DRIVER")
						.requestMatchers(SCHOOL_ADMIN_ONLY).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(POST, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(PUT, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(PATCH, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(DELETE, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(TEACHING_STAFF_ONLY).hasAnyRole(TEACHING_STAFF)
						// Own salary slips; the service checks whose slip it is.
						.requestMatchers(GET, "/v1/staff-salaries/my-salaries", "/v1/staff-salaries/{id}/pdf")
						.authenticated()
						.requestMatchers("/v1/staff-salaries/**").hasAnyRole(SCHOOL_ADMINS)
						// Modules a teacher gets through the Role & Permission page.
						.requestMatchers(GET, "/v1/student/dashboard").authenticated()
						// Fee and exam screens pick a student from this list (see StudentController for what they get).
						.requestMatchers(GET, "/v1/student/all-student")
						.access(access.can(READ, STUDENT, STUDENT_FEE, PAYMENT, EXAM))
						.requestMatchers(PUT, "/v1/student/delete-student/{id}")
						.access(access.can(Action.DELETE, STUDENT))
						.requestMatchers("/v1/student/**", "/v1/student-class-sections/**").access(access.module(STUDENT))
						.requestMatchers(GET, "/v1/fee-structures/**")
						.access(access.can(READ, FEE_STRUCTURE, STUDENT_FEE))
						.requestMatchers("/v1/fee-structures/**").access(access.module(FEE_STRUCTURE))
						.requestMatchers("/v1/student-fees/{id}/payments", "/v1/student-fees/all-payment")
						.access(access.module(PAYMENT))
						.requestMatchers(POST, "/v1/student-fees/overdue/mark").access(access.can(UPDATE, STUDENT_FEE))
						.requestMatchers(GET, "/v1/student-fees/**").access(access.can(READ, STUDENT_FEE, PAYMENT))
						.requestMatchers("/v1/student-fees/**", "/v1/student-concessions/**")
						.access(access.module(STUDENT_FEE))
						.requestMatchers(GET, "/v1/announcements/active").authenticated()
						.requestMatchers("/v1/notice-boards/**", "/v1/announcements/**").access(access.module(NOTICE))
						// Entering marks is one job, so adding, changing and removing a result all need "Edit".
						.requestMatchers(GET, "/v1/exam-results/**").access(access.can(READ, EXAM))
						.requestMatchers("/v1/exam-results/**").access(access.can(UPDATE, EXAM))
						.requestMatchers("/v1/exams/{id}/subjects").access(access.can(UPDATE, EXAM))
						.requestMatchers("/v1/exams/**", "/v1/exam-questions/**", "/v1/questions/**", "/v1/test-exam/**")
						.access(access.module(EXAM))
						.requestMatchers("/v1/periods/**", "/v1/weekly-timetables/**").access(access.module(TIMETABLE))
						.anyRequest().authenticated())
				.sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
				.authenticationProvider(authenticationProvider)
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.addFilterBefore(companyKeyFilter, JwtAuthenticationFilter.class)
				.logout(logout -> logout.logoutUrl("/v1/auth/logout").addLogoutHandler(logoutHandler)
						.logoutSuccessHandler(
								(request, response, authentication) -> SecurityContextHolder.clearContext()));

		return http.build();
	}
}
