package com.hipro.school.backend.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Autowired
	private FeatureInterceptor featureInterceptor;

	@Autowired
	private SubscriptionInterceptor subscriptionInterceptor;

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(subscriptionInterceptor).addPathPatterns("/v1/**")
				.excludePathPatterns("/v1/company/**", "/v1/free/**", "/v1/auth/**");
		registry.addInterceptor(featureInterceptor).addPathPatterns("/v1/**");
	}

	// Same directory FileUploaderService writes to, so each deployment serves its own uploads.
	@Value("${file.upload-dir:/opt/upload-files/}")
	private String uploadDir;

	// Per-deployment extra origins (comma-separated), e.g. CORS_ALLOWED_ORIGINS=https://school.example
	@Value("${cors.allowed-origins:}")
	private String extraAllowedOrigins;

	@Value("${origin.url:}")
	private String originUrl;

//	@Bean
//	CorsConfigurationSource corsConfigurationSource() {
//		CorsConfiguration configuration = new CorsConfiguration();
//		configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://62.72.57.219:3000"));
//		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
//		configuration.setAllowedHeaders(Arrays.asList("Authorization", "Requestor-Type", "Content-Type"));
//		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//		source.registerCorsConfiguration("/**", configuration);
//		return source;
//	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		List<String> origins = new ArrayList<>(Arrays.asList(
			"http://localhost:3000", "http://localhost:3008",
			"http://localhost:7979", "http://localhost:5500",
			"http://127.0.0.1:5500", "http://127.0.0.1:8080",
			"http://76.13.245.49:3008"
		));
		Stream.concat(Arrays.stream(extraAllowedOrigins.split(",")), Stream.of(originUrl))
			.map(String::trim)
			.map(origin -> origin.endsWith("/") ? origin.substring(0, origin.length() - 1) : origin)
			.filter(origin -> !origin.isEmpty() && !origins.contains(origin))
			.forEach(origins::add);
		configuration.setAllowedOrigins(origins);
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
		configuration.setAllowedHeaders(Arrays.asList("Authorization", "Requestor-Type", "Content-Type", "*"));
		configuration.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/images/**").addResourceLocations("file:/var/www/images/travel-portal/");
		String location = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
		registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + location);
	}
}
