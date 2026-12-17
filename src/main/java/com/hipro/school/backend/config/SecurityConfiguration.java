package com.hipro.school.backend.config;

import static com.hipro.school.backend.entities.Role.ADMIN;
import static com.hipro.school.backend.enums.Permission.ADMIN_CREATE;
import static com.hipro.school.backend.enums.Permission.ADMIN_DELETE;
import static com.hipro.school.backend.enums.Permission.ADMIN_READ;
import static com.hipro.school.backend.enums.Permission.ADMIN_UPDATE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_CREATE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_DELETE;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_READ;
import static com.hipro.school.backend.enums.Permission.SUPERADMIN_UPDATE;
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

	/** Every method — only school admins use these screens. */
	private static final String[] SCHOOL_ADMIN_ONLY = { "/v1/admin/**", "/v1/staff-permissions/**",
			"/v1/access-attribute/**", "/v1/staff-salary-templates/**", "/v1/school-leads/**",
			"/v1/branches/**", "/v1/ai/**" };

	/** Changes need a school admin; reads stay open to signed-in users (the site, panels and dashboards read them). */
	private static final String[] SCHOOL_ADMIN_WRITES = { "/v1/website-*/**", "/v1/about-us/**", "/v1/colour-theme/**",
			"/v1/youtube-testimonial/**", "/v1/school/**", "/v1/class/**", "/v1/subject/**", "/v1/class-subjects/**",
			"/v1/fee-structures/**", "/v1/student-fees/**", "/v1/student-concessions/**", "/v1/staff-salaries/**",
			"/v1/periods/**", "/v1/weekly-timetables/**", "/v1/holiday/**", "/v1/student-class-sections/**",
			"/v1/student-subject-section-mapping/**", "/v1/student/**" };

	/** Teachers create exams, questions, results and notices too, and check their students in. */
	private static final String[] TEACHING_WRITES = { "/v1/exams/**", "/v1/exam-results/**", "/v1/questions/**",
			"/v1/exam-questions/**", "/v1/notice-boards/**", "/v1/announcements/**",
			"/v1/api/attendance/student-check-in" };

	private static final String[] WHITE_LIST_URL = { "/v1/auth/**", "/v2/api-docs","/v1/free/**", "/v3/api-docs","/api/upload/**","/health",
			"/v1/website-content/**", "/v3/api-docs/**", "/swagger-resources", "/swagger-resources/**", "/configuration/ui",
			"/configuration/security", "/swagger-ui/**", "/webjars/**", "/swagger-ui.html", "/ws", "/ws/**", "/uploads/**" };
	
	private final JwtAuthenticationFilter jwtAuthFilter;

	private final CompanyKeyFilter companyKeyFilter;
	
	private final AuthenticationProvider authenticationProvider;
	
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
						.requestMatchers(SCHOOL_ADMIN_ONLY).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(POST, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(PUT, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(PATCH, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						.requestMatchers(DELETE, SCHOOL_ADMIN_WRITES).hasAnyRole(SCHOOL_ADMINS)
						// Teaching content: school admins and teachers can change it; everyone signed in can read.
						.requestMatchers(POST, TEACHING_WRITES).hasAnyRole(TEACHING_STAFF)
						.requestMatchers(PUT, TEACHING_WRITES).hasAnyRole(TEACHING_STAFF)
						.requestMatchers(PATCH, TEACHING_WRITES).hasAnyRole(TEACHING_STAFF)
						.requestMatchers(DELETE, TEACHING_WRITES).hasAnyRole(TEACHING_STAFF)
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
