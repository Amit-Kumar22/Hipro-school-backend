package com.hipro.school.backend.services;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hipro.school.backend.dtos.AccessPermissionResponse;
import com.hipro.school.backend.dtos.PageResponse;
import com.hipro.school.backend.dtos.PermissionRequest;
import com.hipro.school.backend.dtos.StaffAccessControlResponse;
import com.hipro.school.backend.dtos.StaffPermissionRequest;
import com.hipro.school.backend.dtos.UserResponse;
import com.hipro.school.backend.entities.AccessAttribute;
import com.hipro.school.backend.entities.AccessPermission;
import com.hipro.school.backend.entities.StaffAccessControl;
import com.hipro.school.backend.entities.User;
import com.hipro.school.backend.enums.AccessAttributeName;
import com.hipro.school.backend.exceptions.ResourceNotFoundException;
import com.hipro.school.backend.repositories.AccessAttributeRepository;
import com.hipro.school.backend.repositories.StaffAccessControlRepository;
import com.hipro.school.backend.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StaffService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private StaffAccessControlRepository staffAccessControlRepository;

	@Autowired
	private AccessAttributeRepository accessAttributeRepository;


	@Transactional
	public PageResponse<StaffAccessControlResponse> getAllStaffPermission(Pageable pageable) {
		log.info(">>getAllStaffPermission({})", pageable);
		Page<StaffAccessControlResponse> staffs = staffAccessControlRepository.findAll(pageable)
				.map(this::mapToResponse);
		return PageResponse.from(staffs);
	}

	@Transactional
	public List<StaffAccessControlResponse> getUserStaffPermission(String email) {
		log.info(">> getUserStaffPermission(email={})", email);
		return staffAccessControlRepository.findFirstByStaffEmailOrderByIdDesc(email).stream().map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	public StaffAccessControlResponse getStaffByPermissionId(Long id) {
		log.info("Fetching staff permissions by id: {}", id);
		StaffAccessControl sc = staffAccessControlRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Staff Access Control Not Found Please Add Permissions "));
		return mapToResponse(sc);
	}

	/** Saves the full set of switches for a staff user, whether or not they had any before. */
	@Transactional
	public StaffAccessControl saveStaffPermissions(StaffPermissionRequest dto) {
		log.info("Saving staff permissions for user id: {}", dto.getUserId());
		User user = userRepository.findById(dto.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getUserId()));

		StaffAccessControl accessControl = staffAccessControlRepository.findFirstByStaffEmailOrderByIdDesc(user.getEmail()).orElseGet(() -> {
			StaffAccessControl created = new StaffAccessControl();
			created.setStaff(user);
			return created;
		});

		// Change the entity's own list: Hibernate rejects a replaced one (orphanRemoval).
		List<AccessPermission> permissions = accessControl.getPermissions();
		Map<Long, AccessPermission> existing = permissions.stream()
				.collect(Collectors.toMap(p -> p.getAttribute().getId(), p -> p));
		Set<Long> requested = dto.getPermissions().stream().map(PermissionRequest::getAttributeId)
				.collect(Collectors.toSet());
		permissions.removeIf(p -> !requested.contains(p.getAttribute().getId()));

		for (PermissionRequest p : dto.getPermissions()) {
			AccessPermission permission = existing.computeIfAbsent(p.getAttributeId(), attributeId -> {
				AccessPermission created = new AccessPermission();
				created.setStaffAccessControl(accessControl);
				created.setAttribute(accessAttributeRepository.findById(attributeId)
						.orElseThrow(() -> new ResourceNotFoundException("Attribute not found: " + attributeId)));
				permissions.add(created);
				return created;
			});
			permission.setCanAdd(p.isCanAdd());
			permission.setCanUpdate(p.isCanUpdate());
			permission.setCanDelete(p.isCanDelete());
			permission.setCanRead(p.isCanRead());
		}
		return staffAccessControlRepository.save(accessControl);
	}

	@Transactional
	public AccessPermissionResponse getAccessPermission(String email, AccessAttributeName attributeName) {
		log.info(">> getAccessPermission(email={}, attribute={})", email, attributeName);

		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

		AccessPermission permission = staffAccessControlRepository.findFirstByStaffEmailOrderByIdDesc(user.getEmail()).map(StaffAccessControl::getPermissions)
				.orElse(List.of()).stream()
				.filter(p -> p.getAttribute() != null && p.getAttribute().getAttributeName() == attributeName)
				.findFirst().orElse(null);

		if (permission == null) {
			return AccessPermissionResponse.denied(attributeName);
		}

		return AccessPermissionResponse.of(attributeName, permission.isCanAdd(), permission.isCanUpdate(),
				permission.isCanDelete(), permission.isCanRead());
	}

	public StaffAccessControlResponse mapToResponse(StaffAccessControl entity) {

		StaffAccessControlResponse res = new StaffAccessControlResponse();
		res.setId(entity.getId());
		res.setCreated(entity.getCreated());
		res.setUpdated(entity.getUpdated());
		// map staff
		UserResponse userRes = modelMapper.map(entity.getStaff(), UserResponse.class);
		res.setStaff(userRes);
		// map permissions
		res.setPermissions(entity.getPermissions());
		return res;
	}

}
