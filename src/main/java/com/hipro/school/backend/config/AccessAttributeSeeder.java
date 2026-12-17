package com.hipro.school.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.hipro.school.backend.entities.AccessAttribute;
import com.hipro.school.backend.enums.AccessAttributeName;
import com.hipro.school.backend.repositories.AccessAttributeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Makes sure every module listed in {@link AccessAttributeName} exists as an access attribute,
 * so the Role & Permission screen has modules to grant on a fresh school database.
 * Only adds missing ones; never changes or removes existing rows.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessAttributeSeeder implements ApplicationRunner {

	private final AccessAttributeRepository repository;

	@Override
	public void run(ApplicationArguments args) {
		int added = 0;
		for (AccessAttributeName name : AccessAttributeName.values()) {
			if (!repository.existsByAttributeName(name)) {
				AccessAttribute attribute = new AccessAttribute();
				attribute.setAttributeName(name);
				repository.save(attribute);
				added++;
			}
		}
		if (added > 0) {
			log.info("Added {} missing access attributes", added);
		}
	}
}
