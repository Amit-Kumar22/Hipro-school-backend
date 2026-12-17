package com.hipro.school.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hipro.school.backend.dtos.ApiResponse;
import com.hipro.school.backend.dtos.PageResponse;
import com.hipro.school.backend.dtos.WebsiteInfoItemRequest;
import com.hipro.school.backend.entities.WebsiteInfoItem;
import com.hipro.school.backend.enums.WebsiteInfoCategory;
import com.hipro.school.backend.services.WebsiteInfoItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Tag(name = "Website Info Item APIs", description = "Programs, activities, admission info, timings and uniform shown on the public site")
@RestController
@RequestMapping("/v1/website-info-item")
public class WebsiteInfoItemController {

	@Autowired
	private WebsiteInfoItemService service;

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN', 'PRINCIPAL')")
	@Operation(summary = "Create a website info item")
	public ResponseEntity<ApiResponse<WebsiteInfoItem>> create(@Valid @RequestBody WebsiteInfoItemRequest request) {
		log.info(">> create({})", request);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(HttpStatus.CREATED,
				"Website info item created successfully", service.create(request)));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN', 'PRINCIPAL')")
	@Operation(summary = "Update a website info item")
	public ResponseEntity<ApiResponse<WebsiteInfoItem>> update(@PathVariable Long id,
			@Valid @RequestBody WebsiteInfoItemRequest request) {
		log.info(">> update({}, {})", id, request);
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Website info item updated successfully",
				service.update(id, request)));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a website info item by id")
	public ResponseEntity<ApiResponse<WebsiteInfoItem>> getById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Website info item fetched successfully",
				service.getEntity(id)));
	}

	@GetMapping
	@Operation(summary = "List website info items", description = "Paginated; pass category to list one kind only.")
	public ResponseEntity<PageResponse<WebsiteInfoItem>> getAll(
			@RequestParam(required = false) WebsiteInfoCategory category, Pageable pageable) {
		return ResponseEntity.ok(service.getAll(category, pageable));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN', 'PRINCIPAL')")
	@Operation(summary = "Delete a website info item")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		log.info(">> delete({})", id);
		service.delete(id);
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Website info item deleted successfully", null));
	}
}
