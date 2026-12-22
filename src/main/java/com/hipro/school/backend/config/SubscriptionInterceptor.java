package com.hipro.school.backend.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.hipro.school.backend.security.AuthDetailsProvider;
import com.hipro.school.backend.services.FeatureService;
import com.hipro.school.backend.services.SubscriptionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * While the school is locked, signed-in users get nothing but the lock message. The public
 * website keeps working, and so does the company's own Super Admin.
 */
@Component
@RequiredArgsConstructor
public class SubscriptionInterceptor implements HandlerInterceptor {

	private final SubscriptionService subscriptionService;
	private final FeatureService featureService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (AuthDetailsProvider.getLoggedEmail() != null && !AuthDetailsProvider.hasRole("SUPERADMIN")) {
			subscriptionService.requireUnlocked();
			if (FeatureService.WEBSITE_ROLES.stream().noneMatch(AuthDetailsProvider::hasRole)) {
				featureService.requireAppAccess("");
			}
		}
		return true;
	}
}
