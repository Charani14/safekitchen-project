package com.safekitchen.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

	public static final String COOKIE_NAME = "SK_TOKEN";

	private final JwtUtil jwtUtil;
	private final com.safekitchen.repository.UserRepository userRepository;

	public JwtAuthFilter(JwtUtil jwtUtil, com.safekitchen.repository.UserRepository userRepository) {
		this.jwtUtil = jwtUtil;
		this.userRepository = userRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, jakarta.servlet.ServletException {
		String token = resolveToken(request);
		if (token != null) {
			try {
				Claims claims = jwtUtil.parse(token); //signature and expiry
				String email = claims.getSubject();
				String role = claims.get("role", String.class);
				if (userRepository.existsByEmail(email)) {
					var auth = new UsernamePasswordAuthenticationToken(email, null,
							List.of(new SimpleGrantedAuthority("ROLE_" + role)));
					SecurityContextHolder.getContext().setAuthentication(auth);
				}
			} catch (JwtException | IllegalArgumentException e) {
			}
		}
		chain.doFilter(request, response);
	}

	private String resolveToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {
			return header.substring(7);
		}
		// cookie check
		if (request.getCookies() != null) {
			for (Cookie c : request.getCookies()) {
				if (COOKIE_NAME.equals(c.getName())) {
					return c.getValue();
				}
			}
		}
		return null;
	}
}