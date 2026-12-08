package dev.adflow.team;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.session.jdbc.config.annotation.web.http.EnableJdbcHttpSession;

@Configuration
@EnableJdbcHttpSession
class TeamSecurity {
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
		repository.setCookiePath("/");
		http.csrf(csrf -> csrf.csrfTokenRepository(repository)
				.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/api/actuator/health", "/api/openapi", "/api/demo/start", "/api/auth/dev-login").permitAll()
				.requestMatchers("/api/**").authenticated().anyRequest().permitAll())
			.exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) -> response.sendError(401)))
			.addFilterBefore(new OncePerRequestFilter() {
				@Override
				protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
						throws ServletException, IOException {
					String path = request.getRequestURI();
					var authentication = SecurityContextHolder.getContext().getAuthentication();
					if (path.startsWith("/api/") && !java.util.Set.of("/api/actuator/health", "/api/openapi", "/api/demo/start", "/api/auth/dev-login").contains(path)
							&& (authentication == null || authentication instanceof AnonymousAuthenticationToken || !authentication.isAuthenticated())) {
						response.sendError(401);
						return;
					}
					chain.doFilter(request, response);
				}
			}, CsrfFilter.class)
			.addFilterAfter(new OncePerRequestFilter() {
				@Override
				protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
						throws ServletException, IOException {
					if ("GET".equals(request.getMethod()) && "/api/actuator/health".equals(request.getRequestURI())) {
						var token = repository.loadToken(request);
						if (token == null) repository.saveToken(repository.generateToken(request), request, response);
					}
					chain.doFilter(request, response);
				}
			}, CsrfFilter.class);
		return http.build();
	}
}
