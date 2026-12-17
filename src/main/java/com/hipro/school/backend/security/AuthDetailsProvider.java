package com.hipro.school.backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.hipro.school.backend.repositories.UserRepository;

@Service
public class AuthDetailsProvider {

	@Autowired
	private UserRepository userRepository;

	/**
	 * Email of the user making the current request, or null when nobody is signed in.
	 * Read from this request's own security context (thread-local), so concurrent
	 * requests from different users never see each other's identity.
	 */
	public static String getLoggedEmail() {
		Authentication auth = currentAuthentication();
		return auth == null ? null : auth.getName();
	}

	/** True when the signed-in user has the given role, e.g. hasRole("SUPERADMIN"). */
	public static boolean hasRole(String role) {
		Authentication auth = currentAuthentication();
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
	}

	public Object getLoggedUserDetails() {
		return userRepository.findByEmail(getLoggedEmail());
	}

	private static Authentication currentAuthentication() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
			return null;
		}
		return auth;
	}
}
