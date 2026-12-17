package com.hipro.school.backend.dtos;

import java.util.List;

import com.hipro.school.backend.entities.Branch;

public record BranchResponse(Long id, String name, String address, Double latitude, Double longitude,
		Double allowedRadiusMeters, boolean active, List<MappedTeacher> teachers, List<MappedClass> classes) {

	public record MappedTeacher(Long userId, String fullName) {
	}

	public record MappedClass(Long id, String className) {
	}

	public static BranchResponse from(Branch b) {
		return new BranchResponse(b.getId(), b.getName(), b.getAddress(), b.getLatitude(), b.getLongitude(),
				b.getAllowedRadiusMeters(), b.isActive(),
				b.getTeachers().stream().map(t -> new MappedTeacher(t.getId(), t.getFullName())).toList(),
				b.getClasses().stream().map(c -> new MappedClass(c.getId(), c.getClassName())).toList());
	}
}
