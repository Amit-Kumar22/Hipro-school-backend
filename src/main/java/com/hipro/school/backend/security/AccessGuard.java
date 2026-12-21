package com.hipro.school.backend.security;

import java.util.Arrays;
import java.util.Set;
import java.util.function.Supplier;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.hipro.school.backend.entities.AccessPermission;
import com.hipro.school.backend.entities.Student;
import com.hipro.school.backend.entities.User;
import com.hipro.school.backend.enums.AccessAttributeName;
import com.hipro.school.backend.repositories.StaffAccessControlRepository;
import com.hipro.school.backend.repositories.StudentRepository;

import lombok.RequiredArgsConstructor;

/**
 * Decides who may do what, in one place. School admins may do everything in a module. Other staff
 * need the matching switch on the Role & Permission page. Students and parents never get module
 * access: they only reach their own records, through the {@code require...} checks.
 */
@Component
@RequiredArgsConstructor
public class AccessGuard {

	public enum Action {
		READ, ADD, UPDATE, DELETE
	}

	private static final Set<String> SCHOOL_ADMIN_ROLES = Set.of("ROLE_SUPERADMIN", "ROLE_ADMIN", "ROLE_PRINCIPAL");
	private static final Set<String> STAFF_ROLES = Set.of("ROLE_TEACHER", "ROLE_STAFF");

	private final StaffAccessControlRepository staffAccessControlRepository;
	private final StudentRepository studentRepository;
	private final TransactionTemplate transactionTemplate;

	// ─── Modules (used by SecurityConfiguration) ─────────────────────────────

	/** GET needs View, POST needs Create, PUT/PATCH need Edit and DELETE needs Delete on the module. */
	public AuthorizationManager<RequestAuthorizationContext> module(AccessAttributeName module) {
		return (auth, context) -> decide(auth, actionOf(context.getRequest().getMethod()), module);
	}

	/** For routes whose HTTP method doesn't say what they do. Any one of the modules is enough. */
	public AuthorizationManager<RequestAuthorizationContext> can(Action action, AccessAttributeName... modules) {
		return (auth, context) -> decide(auth, action, modules);
	}

	private AuthorizationDecision decide(Supplier<Authentication> auth, Action action, AccessAttributeName... modules) {
		return new AuthorizationDecision(isAllowed(auth.get(), action, modules));
	}

	private static Action actionOf(String httpMethod) {
		return switch (httpMethod) {
		case "GET", "HEAD", "OPTIONS" -> Action.READ;
		case "POST" -> Action.ADD;
		case "DELETE" -> Action.DELETE;
		default -> Action.UPDATE;
		};
	}

	// ─── The signed-in user ──────────────────────────────────────────────────

	public boolean isSchoolAdmin() {
		return hasAnyRole(AuthDetailsProvider.currentAuthentication(), SCHOOL_ADMIN_ROLES);
	}

	/** True when the signed-in user may do this in any of the modules. */
	public boolean isAllowed(Action action, AccessAttributeName... modules) {
		return isAllowed(AuthDetailsProvider.currentAuthentication(), action, modules);
	}

	private boolean isAllowed(Authentication auth, Action action, AccessAttributeName... modules) {
		if (auth == null || !auth.isAuthenticated()) {
			return false;
		}
		if (hasAnyRole(auth, SCHOOL_ADMIN_ROLES)) {
			return true;
		}
		if (!hasAnyRole(auth, STAFF_ROLES)) {
			return false;
		}
		// Runs before the web request's own session opens, so it needs a transaction for the lazy list.
		return Boolean.TRUE.equals(transactionTemplate.execute(status -> staffAccessControlRepository
				.findFirstByStaffEmailOrderByIdDesc(auth.getName()).stream().flatMap(control -> control.getPermissions().stream())
				.anyMatch(permission -> covers(permission, action, modules))));
	}

	private static boolean covers(AccessPermission permission, Action action, AccessAttributeName... modules) {
		if (permission.getAttribute() == null
				|| !Arrays.asList(modules).contains(permission.getAttribute().getAttributeName())) {
			return false;
		}
		return switch (action) {
		case READ -> permission.isCanRead();
		case ADD -> permission.isCanAdd();
		case UPDATE -> permission.isCanUpdate();
		case DELETE -> permission.isCanDelete();
		};
	}

	private static boolean hasAnyRole(Authentication auth, Set<String> roles) {
		return auth != null && auth.getAuthorities().stream().anyMatch(a -> roles.contains(a.getAuthority()));
	}

	// ─── Other people's records ──────────────────────────────────────────────

	/** The record's owner, or a school admin. */
	public void requireOwnerOrAdmin(User owner) {
		require(isSchoolAdmin() || isMe(owner));
	}

	/** Own record; a student's record also for their parent, class teacher and staff who may view students. */
	public void requireCanView(User person) {
		require(isSchoolAdmin() || isMe(person) || studentRepository.findByStudentUser_Id(person.getId())
				.filter(this::isTheirStudent).isPresent());
	}

	/** The student, their parent, their class teacher, staff who may view students, or a school admin. */
	public void requireCanView(Student student) {
		require(isSchoolAdmin() || isMe(student.getStudentUser()) || isTheirStudent(student));
	}

	/** Attendance and leave decisions: the student's class teacher or a school admin. */
	public void requireClassTeacherOf(Student student) {
		require(isSchoolAdmin() || isClassTeacherOf(student));
	}

	public void requireClassTeacherOf(User studentUser) {
		require(isSchoolAdmin() || studentRepository.findByStudentUser_Id(studentUser.getId())
				.filter(this::isClassTeacherOf).isPresent());
	}

	public void requireSchoolAdmin() {
		require(isSchoolAdmin());
	}

	private boolean isTheirStudent(Student student) {
		return isMe(student.getParentUser()) || isClassTeacherOf(student)
				|| isAllowed(Action.READ, AccessAttributeName.STUDENT);
	}

	private boolean isClassTeacherOf(Student student) {
		return student.getSchoolClass() != null && isMe(student.getSchoolClass().getUser());
	}

	private static boolean isMe(User user) {
		String email = AuthDetailsProvider.getLoggedEmail();
		return user != null && email != null && email.equalsIgnoreCase(user.getEmail());
	}

	private static void require(boolean allowed) {
		if (!allowed) {
			throw new AccessDeniedException("You do not have permission to access this record.");
		}
	}
}
