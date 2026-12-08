package dev.adflow.team;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
class MeController {
	private final JdbcTemplate jdbc;
	private final Clock clock;

	MeController(JdbcTemplate jdbc, Clock clock) { this.jdbc = jdbc; this.clock = clock; }

	@GetMapping
	MeResponse me(Authentication authentication) {
		UUID userId = UUID.fromString(authentication.getName());
		Instant now = clock.instant();
		return jdbc.queryForObject("""
			update users u set last_seen_at = ? from memberships m join teams t on t.id = m.team_id
			where u.id = ? and m.user_id = u.id
			returning u.id, u.display_name, m.role, t.id, t.name, t.demo, u.last_seen_at
			""", (rs, row) -> new MeResponse(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3),
				new TeamResponse(rs.getObject(4, UUID.class), rs.getString(5), rs.getBoolean(6)), rs.getObject(7, OffsetDateTime.class).toInstant()), OffsetDateTime.ofInstant(now, ZoneOffset.UTC), userId);
	}

	record MeResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String role,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) TeamResponse team,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant lastSeenAt) {}
	record TeamResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean demo) {}
}
