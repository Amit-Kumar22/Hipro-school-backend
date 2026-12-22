package com.hipro.school.backend.services;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hipro.school.backend.entities.Role;
import com.hipro.school.backend.repositories.StudentRepository;
import com.hipro.school.backend.repositories.TeacherRepository;
import com.hipro.school.backend.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** How much the school uses the app, for the company panel. Counts only, never people's data. */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageService {

	/** Walking the upload folder is slow on a big school, so its size is measured at most this often. */
	private static final long STORAGE_CACHE_MILLIS = 10 * 60 * 1000L;

	private final UserRepository userRepository;
	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final JdbcTemplate jdbcTemplate;

	@Value("${file.upload-dir:/opt/upload-files/}")
	private String uploadDir;

	private volatile long storageBytes = -1;
	private volatile long storageMeasuredAt;

	public record Usage(long students, long teachers, long staff, long parents, long drivers, long admins,
			long loginsToday, long loginsLast7Days, LocalDateTime lastLogin, long storageBytes, long databaseBytes,
			Instant runningSince) {
	}

	@Transactional(readOnly = true)
	public Usage get() {
		LocalDate today = LocalDate.now(SubscriptionService.ZONE);
		return new Usage(studentRepository.count(), teacherRepository.count(), userRepository.countByRole(Role.STAFF),
				userRepository.countByRole(Role.PARENT), userRepository.countByRole(Role.DRIVER),
				userRepository.countByRole(Role.ADMIN) + userRepository.countByRole(Role.PRINCIPAL),
				userRepository.countLoginsSince(today.atStartOfDay()),
				userRepository.countLoginsSince(today.minusDays(6).atStartOfDay()),
				userRepository.findLastLogin(), storageBytes(), databaseBytes(),
				Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().getStartTime()));
	}

	private long databaseBytes() {
		Long bytes = jdbcTemplate.queryForObject(
				"SELECT COALESCE(SUM(data_length + index_length), 0) FROM information_schema.tables WHERE table_schema = DATABASE()",
				Long.class);
		return bytes == null ? 0 : bytes;
	}

	private long storageBytes() {
		if (System.currentTimeMillis() - storageMeasuredAt > STORAGE_CACHE_MILLIS) {
			Path root = Paths.get(uploadDir);
			try (Stream<Path> files = Files.walk(root)) {
				storageBytes = files.filter(Files::isRegularFile).mapToLong(file -> {
					try {
						return Files.size(file);
					} catch (IOException e) {
						return 0;
					}
				}).sum();
			} catch (IOException | RuntimeException e) {
				log.warn("Could not measure the upload folder {}: {}", root, e.getMessage());
				storageBytes = -1;
			}
			storageMeasuredAt = System.currentTimeMillis();
		}
		return storageBytes;
	}
}
