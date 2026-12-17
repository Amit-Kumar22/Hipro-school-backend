package com.hipro.school.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hipro.school.backend.entities.Branch;

public interface BranchRepository extends JpaRepository<Branch, Long> {

	List<Branch> findAllByOrderByIdAsc();

	@Query("SELECT b FROM Branch b JOIN b.teachers t WHERE t.id = :userId AND b.isActive = true ORDER BY b.id")
	List<Branch> findActiveByTeacher(@Param("userId") Long userId);

	@Query("SELECT b FROM Branch b JOIN b.classes c WHERE c.id = :classId AND b.isActive = true ORDER BY b.id")
	List<Branch> findActiveByClass(@Param("classId") Long classId);
}
