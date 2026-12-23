package com.safekitchen.config;

import com.safekitchen.security.JwtAuthFilter;
import com.safekitchen.security.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(); //plane txt se encrypted mai convert krke dtabase mai daalta hai.
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwtUtil,
			com.safekitchen.repository.UserRepository userRepository) throws Exception {
		http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/register", "/access-denied", "/error", "/css/**", "/api/auth/**",
								"/", "/hotels/**", "/uploads/**", "/images/**", "/favicon.svg")
						.permitAll().requestMatchers("/officer/**").hasRole("OFFICER").requestMatchers("/manager/**")
						.hasRole("MANAGER").requestMatchers("/staff/**").hasRole("STAFF")
						.requestMatchers(HttpMethod.GET, "/api/stocks/**").hasAnyRole("MANAGER", "STAFF")
						.requestMatchers("/api/stocks/**").hasRole("STAFF").anyRequest().authenticated())
				.exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
					if (req.getRequestURI().startsWith("/api")) {
						res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
					} else {
						res.sendRedirect("/login");
					}
				}).accessDeniedHandler((req, res, ex) -> {
					if (req.getRequestURI().startsWith("/api")) {
						res.sendError(HttpServletResponse.SC_FORBIDDEN);
					} else {
						res.sendRedirect("/access-denied");
					}
				}))
				.addFilterBefore(new JwtAuthFilter(jwtUtil, userRepository), UsernamePasswordAuthenticationFilter.class)
				.logout(l -> l.logoutUrl("/logout").invalidateHttpSession(true).clearAuthentication(true)
						.deleteCookies(JwtAuthFilter.COOKIE_NAME, "JSESSIONID").logoutSuccessUrl("/login?logout")
						.permitAll());
		return http.build();
	}
}
