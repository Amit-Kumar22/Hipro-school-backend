package com.hipro.school.backend.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hipro.school.backend.dtos.BranchRequest;
import com.hipro.school.backend.dtos.BranchResponse;
import com.hipro.school.backend.entities.Branch;
import com.hipro.school.backend.entities.Role;
import com.hipro.school.backend.entities.SchoolClass;
import com.hipro.school.backend.entities.User;
import com.hipro.school.backend.enums.SchoolFeature;
import com.hipro.school.backend.exceptions.ResourceNotFoundException;
import com.hipro.school.backend.exceptions.ServiceException;
import com.hipro.school.backend.repositories.BranchRepository;
import com.hipro.school.backend.repositories.SchoolClassRepository;
import com.hipro.school.backend.repositories.SchoolRepository;
import com.hipro.school.backend.repositories.StudentRepository;
import com.hipro.school.backend.repositories.UserRepository;
import com.hipro.school.backend.util.Geofence;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BranchService {

	private final BranchRepository branchRepository;
	private final UserRepository userRepository;
	private final SchoolClassRepository classRepository;
	private final StudentRepository studentRepository;
	private final SchoolRepository schoolRepository;
	private final FeatureService featureService;

	@Transactional(readOnly = true)
	public List<BranchResponse> getAll() {
		return branchRepository.findAllByOrderByIdAsc().stream().map(BranchResponse::from).toList();
	}

	public BranchResponse create(BranchRequest request) {
		log.info("Creating branch {}", request.getName());
		return save(new Branch(), request);
	}

	public BranchResponse update(Long id, BranchRequest request) {
		log.info("Updating branch {}", id);
		return save(getEntity(id), request);
	}

	public void delete(Long id) {
		log.info("Deleting branch {}", id);
		branchRepository.delete(getEntity(id));
	}

	/**
	 * Places where this user's attendance may be marked: the active branches mapped to them
	 * (for a student, to their class), or the main school when nothing is mapped or the school
	 * doesn't have the branches feature.
	 */
	@Transactional(readOnly = true)
	public List<Geofence> getAllowedPlaces(User user) {
		List<Branch> branches = !featureService.isEnabled(SchoolFeature.BRANCHES) ? List.of() : user.getRole() == Role.STUDENT
				? studentRepository.findByStudentUser_Id(user.getId())
						.map(s -> branchRepository.findActiveByClass(s.getSchoolClass().getId())).orElse(List.of())
				: branchRepository.findActiveByTeacher(user.getId());

		Stream<Geofence> places = branches.isEmpty()
				? schoolRepository.findAll().stream().limit(1).map(s -> Geofence.of(s.getSchoolName(), s.getLatitude(),
						s.getLongitude(), s.getAllowedRadiusMeters()))
				: branches.stream().map(b -> Geofence.of(b.getName(), b.getLatitude(), b.getLongitude(),
						b.getAllowedRadiusMeters()));
		return places.filter(Objects::nonNull).toList();
	}

	private BranchResponse save(Branch branch, BranchRequest request) {
		if ((request.getLatitude() == null) != (request.getLongitude() == null)) {
			throw new ServiceException("Set both latitude and longitude, or leave both empty.");
		}
		branch.setName(request.getName().trim());
		branch.setAddress(request.getAddress() == null || request.getAddress().isBlank() ? null : request.getAddress().trim());
		branch.setLatitude(request.getLatitude());
		branch.setLongitude(request.getLongitude());
		branch.setAllowedRadiusMeters(request.getAllowedRadiusMeters() == null ? Geofence.DEFAULT_RADIUS_METERS
				: request.getAllowedRadiusMeters());
		if (request.getActive() != null) {
			branch.setActive(request.getActive());
		}
		if (request.getTeacherUserIds() != null) {
			List<User> teachers = userRepository.findAllById(new HashSet<>(request.getTeacherUserIds()));
			if (teachers.stream().anyMatch(u -> u.getRole() == Role.STUDENT || u.getRole() == Role.PARENT)) {
				throw new ServiceException("Students and parents can't be assigned as branch teachers.");
			}
			branch.setTeachers(new ArrayList<>(teachers));
		}
		if (request.getClassIds() != null) {
			List<SchoolClass> classes = classRepository.findAllById(new HashSet<>(request.getClassIds()));
			branch.setClasses(new ArrayList<>(classes));
		}
		return BranchResponse.from(branchRepository.save(branch));
	}

	private Branch getEntity(Long id) {
		return branchRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Branch not found with id: " + id));
	}
}
