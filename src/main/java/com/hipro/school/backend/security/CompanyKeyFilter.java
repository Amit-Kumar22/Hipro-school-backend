package com.hipro.school.backend.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lets the company panel call /v1/company/** with this school's own key (COMPANY_KEY).
 * Without a configured key of at least 32 characters, nobody gets in.
 */
@Component
public class CompanyKeyFilter extends OncePerRequestFilter {

	public static final String ROLE = "COMPANY";
	private static final String HEADER = "X-Company-Key";

	private final byte[] key;

	public CompanyKeyFilter(@Value("${company.key:}") String key) {
		this.key = key.trim().getBytes(StandardCharsets.UTF_8);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getServletPath().startsWith("/v1/company/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String given = request.getHeader(HEADER);
		if (key.length >= 32 && given != null && MessageDigest.isEqual(key, given.getBytes(StandardCharsets.UTF_8))) {
			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("company", null,
					List.of(new SimpleGrantedAuthority("ROLE_" + ROLE))));
		}
		chain.doFilter(request, response);
	}
}
