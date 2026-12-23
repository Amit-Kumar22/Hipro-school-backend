package com.hipro.school.backend.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hipro.school.backend.dtos.CompanyAdminRequest;
import com.hipro.school.backend.dtos.CompanyProfileRequest;
import com.hipro.school.backend.dtos.CompanySubscriptionRequest;
import com.hipro.school.backend.enums.SchoolFeature;
import com.hipro.school.backend.services.CompanyService;
import com.hipro.school.backend.services.FeatureService;
import com.hipro.school.backend.services.SubscriptionService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Called by the company panel only, with this school's key — see CompanyKeyFilter. No school login can use it. */
@Hidden
@RestController
@RequestMapping("/v1/company")
@RequiredArgsConstructor
public class CompanyController {

	private final CompanyService companyService;
	private final FeatureService featureService;
	private final SubscriptionService subscriptionService;

	@GetMapping("/status")
	public CompanyService.Status getStatus() {
		return companyService.getStatus();
	}

	@PutMapping("/features/{feature}")
	public CompanyService.Status setFeature(@PathVariable SchoolFeature feature, @RequestParam boolean enabled) {
		featureService.setEnabled(feature, enabled);
		return companyService.getStatus();
	}

	@PutMapping("/subscription")
	public CompanyService.Status setSubscription(@Valid @RequestBody CompanySubscriptionRequest request) {
		subscriptionService.update(request);
		return companyService.getStatus();
	}

	@PutMapping("/profile")
	public CompanyService.Status setProfile(@Valid @RequestBody CompanyProfileRequest request) {
		companyService.setProfile(request);
		return companyService.getStatus();
	}

	@GetMapping("/admins")
	public List<CompanyService.AdminView> getAdmins() {
		return companyService.getAdmins();
	}

	@PostMapping("/admins")
	public ResponseEntity<CompanyService.Credentials> createAdmin(@Valid @RequestBody CompanyAdminRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createAdmin(request));
	}

	@PostMapping("/admins/{userId}/reset-password")
	public CompanyService.Credentials resetPassword(@PathVariable Long userId) {
		return companyService.resetPassword(userId);
	}
}
