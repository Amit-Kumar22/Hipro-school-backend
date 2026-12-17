package com.hipro.school.backend.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hipro.school.backend.dtos.ApiResponse;
import com.hipro.school.backend.dtos.BranchRequest;
import com.hipro.school.backend.dtos.BranchResponse;
import com.hipro.school.backend.services.BranchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** School admins only — see SCHOOL_ADMIN_ONLY in SecurityConfiguration. */
@RestController
@RequestMapping("/v1/branches")
@RequiredArgsConstructor
@Tag(name = "Branch APIs", description = "School branches, their attendance location and the teachers and classes mapped to them")
public class BranchController {

	private final BranchService branchService;

	@Operation(summary = "List all branches with their mapped teachers and classes")
	@GetMapping
	public ResponseEntity<ApiResponse<List<BranchResponse>>> getAll() {
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Branches fetched successfully.", branchService.getAll()));
	}

	@Operation(summary = "Create a branch")
	@PostMapping
	public ResponseEntity<ApiResponse<BranchResponse>> create(@Valid @RequestBody BranchRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(HttpStatus.CREATED,
				"Branch created successfully.", branchService.create(request)));
	}

	@Operation(summary = "Update a branch")
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<BranchResponse>> update(@PathVariable Long id,
			@Valid @RequestBody BranchRequest request) {
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Branch updated successfully.",
				branchService.update(id, request)));
	}

	@Operation(summary = "Delete a branch", description = "Past attendance keeps the branch name.")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		branchService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
