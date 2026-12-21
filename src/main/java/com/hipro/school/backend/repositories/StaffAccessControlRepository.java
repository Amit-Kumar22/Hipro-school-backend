package com.hipro.school.backend.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hipro.school.backend.entities.StaffAccessControl;

@Repository
public interface StaffAccessControlRepository extends JpaRepository<StaffAccessControl, Long> {

	/** Older versions could save several records for one person; the newest is the one that counts. */
	Optional<StaffAccessControl> findFirstByStaffEmailOrderByIdDesc(String email);

	Page<StaffAccessControl> findAll(Pageable pageable);
	
}
