package dev.adflow.team;

import java.util.List;
import java.util.UUID;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@ConditionalOnProperty(name = "adflow.auth.dev-login", havingValue = "true")
class DevLoginController {
	private final JdbcTemplate jdbc;
	private final Clock clock;
	DevLoginController(JdbcTemplate jdbc, Clock clock) { this.jdbc = jdbc; this.clock = clock; }

	@PostMapping("/api/auth/dev-login")
	void login(@RequestBody Login login, HttpServletRequest request) {
		List<UUID> users = jdbc.query("select u.id from users u join memberships m on m.user_id = u.id where u.email = ?",
				(rs, row) -> rs.getObject(1, UUID.class), login.email());
		if (users.isEmpty()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		jdbc.update("update users set last_seen_at = ? where id = ?", OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC), users.getFirst());
		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(new UsernamePasswordAuthenticationToken(users.getFirst().toString(), null, List.of()));
		SecurityContextHolder.setContext(context);
		request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
	}

	record Login(String email) {}
}
