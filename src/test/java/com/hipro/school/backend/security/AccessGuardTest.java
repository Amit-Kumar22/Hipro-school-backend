package com.hipro.school.backend.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.hipro.school.backend.entities.AccessAttribute;
import com.hipro.school.backend.entities.AccessPermission;
import com.hipro.school.backend.entities.Role;
import com.hipro.school.backend.entities.SchoolClass;
import com.hipro.school.backend.entities.StaffAccessControl;
import com.hipro.school.backend.entities.Student;
import com.hipro.school.backend.entities.User;
import com.hipro.school.backend.enums.AccessAttributeName;
import com.hipro.school.backend.repositories.StaffAccessControlRepository;
import com.hipro.school.backend.repositories.StudentRepository;
import com.hipro.school.backend.security.AccessGuard.Action;

class AccessGuardTest {

	private final StaffAccessControlRepository permissions = mock(StaffAccessControlRepository.class);
	private final StudentRepository students = mock(StudentRepository.class);
	private final TransactionTemplate transaction = mock(TransactionTemplate.class);
	private final AccessGuard guard = new AccessGuard(permissions, students, transaction);

	private final User classTeacher = user(1L, "teacher@t.com");
	private final User child = user(2L, "child@t.com");
	private final User parent = user(3L, "parent@t.com");

	@BeforeEach
	void setUp() {
		when(transaction.execute(any())).thenAnswer(call -> call.<TransactionCallback<?>>getArgument(0)
				.doInTransaction(null));
		SchoolClass schoolClass = new SchoolClass();
		schoolClass.setUser(classTeacher);
		Student student = new Student();
		student.setStudentUser(child);
		student.setParentUser(parent);
		student.setSchoolClass(schoolClass);
		when(students.findByStudentUser_Id(child.getId())).thenReturn(Optional.of(student));
	}

	@AfterEach
	void signOut() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void aSwitchOpensOnlyItsOwnActionAndModule() {
		signIn("teacher@t.com", Role.TEACHER);
		grantStudentRead("teacher@t.com");

		assertTrue(guard.isAllowed(Action.READ, AccessAttributeName.STUDENT));
		assertFalse(guard.isAllowed(Action.UPDATE, AccessAttributeName.STUDENT));
		assertFalse(guard.isAllowed(Action.READ, AccessAttributeName.PAYMENT));
	}

	@Test
	void adminsNeedNoSwitchAndStudentsNeverGetOne() {
		signIn("admin@t.com", Role.ADMIN);
		assertTrue(guard.isAllowed(Action.DELETE, AccessAttributeName.STUDENT));

		signIn("child@t.com", Role.STUDENT);
		grantStudentRead("child@t.com");
		assertFalse(guard.isAllowed(Action.READ, AccessAttributeName.STUDENT));
	}

	@Test
	void aStudentsRecordIsForTheFamilyAndTheirClassTeacher() {
		for (User allowed : List.of(child, parent, classTeacher)) {
			signIn(allowed.getEmail(), allowed == classTeacher ? Role.TEACHER : Role.PARENT);
			assertDoesNotThrow(() -> guard.requireCanView(child));
		}
		signIn("someone@t.com", Role.TEACHER);
		assertThrows(AccessDeniedException.class, () -> guard.requireCanView(child));
	}

	@Test
	void onlyTheClassTeacherDecidesForAStudent() {
		signIn(parent.getEmail(), Role.PARENT);
		assertThrows(AccessDeniedException.class, () -> guard.requireClassTeacherOf(child));

		signIn(classTeacher.getEmail(), Role.TEACHER);
		assertDoesNotThrow(() -> guard.requireClassTeacherOf(child));
	}

	private void grantStudentRead(String email) {
		AccessAttribute attribute = new AccessAttribute(AccessAttributeName.STUDENT);
		AccessPermission permission = new AccessPermission();
		permission.setAttribute(attribute);
		permission.setCanRead(true);
		StaffAccessControl control = new StaffAccessControl();
		control.setPermissions(List.of(permission));
		when(permissions.findFirstByStaffEmailOrderByIdDesc(email)).thenReturn(Optional.of(control));
	}

	private static void signIn(String email, Role role) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(email, null, role.getAuthorities()));
	}

	private static User user(Long id, String email) {
		User user = new User();
		user.setId(id);
		user.setEmail(email);
		return user;
	}
}
