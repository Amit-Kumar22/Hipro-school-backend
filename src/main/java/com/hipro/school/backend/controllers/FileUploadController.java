package com.hipro.school.backend.controllers;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hipro.school.backend.dtos.ApiResponse;
import com.hipro.school.backend.services.FileUploaderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Generic media upload for admin-managed content (website logo, hero slides,
 * gallery, toppers...). Stores the file and returns its public URL, which the
 * caller then saves in whatever record needs it.
 */
@Slf4j
@Tag(name = "File Upload APIs", description = "Upload images, videos or PDFs and get back a public URL")
@RestController
@RequestMapping("/v1/files")
@RequiredArgsConstructor
public class FileUploadController {

	private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
	private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "webm", "mov");
	private static final String PDF_EXTENSION = "pdf";
	private static final String FOLDER_PATTERN = "[a-z0-9-]{1,40}";

	private final FileUploaderService fileUploaderService;

	@Operation(summary = "Upload an image, video or PDF", description = "Uploads one image (jpg, jpeg, png, webp, gif), video (mp4, webm, mov) or PDF and returns its public URL. Admin roles only.")
	// Staff who may admit students upload the student's photo here.
	@PreAuthorize("@accessGuard.isAllowed('ADD', 'STUDENT')")
	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<Map<String, String>>> upload(@RequestParam("file") MultipartFile file,
			@RequestParam(value = "folder", defaultValue = "general") String folder) throws IOException {
		if (file == null || file.isEmpty()) {
			return badRequest("Please choose a file to upload.");
		}
		if (!folder.matches(FOLDER_PATTERN)) {
			return badRequest("Invalid folder name.");
		}
		String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
		extension = extension == null ? "" : extension.toLowerCase(Locale.ROOT);
		String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
		boolean image = IMAGE_EXTENSIONS.contains(extension) && contentType.startsWith("image/");
		boolean video = VIDEO_EXTENSIONS.contains(extension) && contentType.startsWith("video/");
		boolean pdf = PDF_EXTENSION.equals(extension) && contentType.equals("application/pdf");
		if (!image && !video && !pdf) {
			return badRequest("Only images (jpg, jpeg, png, webp, gif), videos (mp4, webm, mov) or PDF files are allowed.");
		}

		log.info(">> upload file: name={}, size={}, folder={}", file.getOriginalFilename(), file.getSize(), folder);
		String url = fileUploaderService.uploadFile(file, "website/" + folder);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.success(HttpStatus.CREATED, "File uploaded successfully.", Map.of("url", url)));
	}

	private static ResponseEntity<ApiResponse<Map<String, String>>> badRequest(String message) {
		return ResponseEntity.badRequest().body(ApiResponse.<Map<String, String>>builder()
				.statusCode(HttpStatus.BAD_REQUEST.value()).message(message).build());
	}
}
