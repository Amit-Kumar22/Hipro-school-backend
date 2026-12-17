package com.hipro.school.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hipro.school.backend.dtos.PageResponse;
import com.hipro.school.backend.dtos.WebsiteInfoItemRequest;
import com.hipro.school.backend.entities.WebsiteInfoItem;
import com.hipro.school.backend.enums.WebsiteInfoCategory;
import com.hipro.school.backend.exceptions.ResourceNotFoundException;
import com.hipro.school.backend.repositories.WebsiteInfoItemRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WebsiteInfoItemService {

	@Autowired
	private WebsiteInfoItemRepository repository;

	public WebsiteInfoItem create(WebsiteInfoItemRequest request) {
		log.info("Creating website info item: {}", request);
		WebsiteInfoItem item = WebsiteInfoItem.builder()
			.category(request.getCategory())
			.title(blankToNull(request.getTitle()))
			.subtitle(blankToNull(request.getSubtitle()))
			.description(blankToNull(request.getDescription()))
			.icon(blankToNull(request.getIcon()))
			.displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
			.active(request.getActive() != null ? request.getActive() : true)
			.build();
		return repository.save(item);
	}

	@Transactional
	public WebsiteInfoItem update(Long id, WebsiteInfoItemRequest request) {
		log.info("Updating website info item id: {}", id);
		WebsiteInfoItem existing = getEntity(id);
		existing.setCategory(request.getCategory());
		existing.setTitle(blankToNull(request.getTitle()));
		existing.setSubtitle(blankToNull(request.getSubtitle()));
		existing.setDescription(blankToNull(request.getDescription()));
		existing.setIcon(blankToNull(request.getIcon()));
		if (request.getDisplayOrder() != null) {
			existing.setDisplayOrder(request.getDisplayOrder());
		}
		if (request.getActive() != null) {
			existing.setActive(request.getActive());
		}
		return repository.save(existing);
	}

	public WebsiteInfoItem getEntity(Long id) {
		return repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Website info item not found with id: " + id));
	}

	public PageResponse<WebsiteInfoItem> getAll(WebsiteInfoCategory category, Pageable pageable) {
		log.info("Fetching website info items, category={}, pageable={}", category, pageable);
		Page<WebsiteInfoItem> page = category == null ? repository.findAll(pageable)
				: repository.findByCategory(category, pageable);
		return PageResponse.from(page);
	}

	public void delete(Long id) {
		log.info("Deleting website info item id: {}", id);
		repository.delete(getEntity(id));
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
