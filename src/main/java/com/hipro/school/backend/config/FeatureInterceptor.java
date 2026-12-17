package com.hipro.school.backend.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import com.hipro.school.backend.enums.SchoolFeature;
import com.hipro.school.backend.services.FeatureService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/** Refuses API calls to a feature that is switched off, whoever makes them. */
@Component
@RequiredArgsConstructor
public class FeatureInterceptor implements HandlerInterceptor {

	private final FeatureService featureService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		// The matched route (e.g. /v1/exams/{id}), so odd spellings of the URL can't slip past.
		Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
		if (route != null) {
			SchoolFeature.forPath(route.toString()).ifPresent(featureService::requireEnabled);
		}
		return true;
	}
}
