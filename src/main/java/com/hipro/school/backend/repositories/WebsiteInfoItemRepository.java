package com.hipro.school.backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hipro.school.backend.entities.WebsiteInfoItem;
import com.hipro.school.backend.enums.WebsiteInfoCategory;

@Repository
public interface WebsiteInfoItemRepository extends JpaRepository<WebsiteInfoItem, Long> {

	Page<WebsiteInfoItem> findByCategory(WebsiteInfoCategory category, Pageable pageable);
}
