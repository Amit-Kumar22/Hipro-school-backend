package com.hipro.school.backend.services;

import java.util.Arrays;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hipro.school.backend.dtos.CompanyAdminRequest;
import com.hipro.school.backend.entities.Role;
import com.hipro.school.backend.entities.User;
import com.hipro.school.backend.enums.SchoolFeature;
import com.hipro.school.backend.enums.UserStatus;
import com.hipro.school.backend.exceptions.ResourceNotFoundException;
import com.hipro.school.backend.exceptions.ServiceException;
import com.hipro.school.backend.repositories.SchoolRepository;
import com.hipro.school.backend.repositories.StudentRepository;
import com.hipro.school.backend.repositories.TeacherRepository;
import com.hipro.school.backend.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** What the company panel can see and do in this school. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CompanyService {

	private static final List<Role> ADMIN_ROLES = List.of(Role.SUPERADMIN, Role.ADMIN, Role.PRINCIPAL);

	private final FeatureService featureService;
	private final SchoolRepository schoolRepository;
	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final SubscriptionService subscriptionService;
	private final UsageService usageService;

	public record FeatureView(String key, String label, String description, boolean enabled) {
	}

	/** students and teachers stay at the top level for panels that read only those. */
	public record Status(String schoolName, long students, long teachers, List<FeatureView> features,
			SubscriptionService.View subscription, UsageService.Usage usage) {
	}

	public record AdminView(Long id, String name, String email, String phone, Role role, UserStatus status) {
		static AdminView of(User u) {
			return new AdminView(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getStatus());
		}
	}

	public record Credentials(String email, String temporaryPassword) {
	}

	@Transactional(readOnly = true)
	public Status getStatus() {
		String name = schoolRepository.findAll().stream().findFirst().map(s -> s.getSchoolName()).orElse(null);
		List<FeatureView> features = Arrays.stream(SchoolFeature.values())
				.map(f -> new FeatureView(f.name(), f.getLabel(), f.getDescription(), featureService.isEnabled(f))).toList();
		UsageService.Usage usage = usageService.get();
		return new Status(name, usage.students(), usage.teachers(), features, subscriptionService.get(), usage);
	}

	@Transactional(readOnly = true)
	public List<AdminView> getAdmins() {
		return ADMIN_ROLES.stream().flatMap(role -> userRepository.findAllByRole(role).stream()).map(AdminView::of).toList();
	}

	public Credentials createAdmin(CompanyAdminRequest request) {
		String email = request.getEmail().trim();
		if (userRepository.findByEmail(email).isPresent()) {
			throw new ServiceException("This email is already registered in the school.");
		}
		String password = AuthenticationService.generateTemporaryPassword();
		User user = new User();
		user.setFullName(request.getName().trim());
		user.setEmail(email);
		user.setPhone(request.getPhone());
		user.setPassword(passwordEncoder.encode(password));
		user.setRole(Role.ADMIN);
		user.setStatus(UserStatus.ACTIVE);
		userRepository.save(user);
		log.info("Admin {} created by the company", email);
		return new Credentials(email, password);
	}

	public Credentials resetPassword(Long userId) {
		User user = userRepository.findById(userId).filter(u -> ADMIN_ROLES.contains(u.getRole()))
				.orElseThrow(() -> new ResourceNotFoundException("Admin not found with id: " + userId));
		String password = AuthenticationService.generateTemporaryPassword();
		user.setPassword(passwordEncoder.encode(password));
		userRepository.save(user);
		log.info("Password of {} reset by the company", user.getEmail());
		return new Credentials(user.getEmail(), password);
	}
}
