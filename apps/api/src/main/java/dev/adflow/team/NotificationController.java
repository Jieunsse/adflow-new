package dev.adflow.team;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/notifications")
class NotificationController {
	private final JdbcTemplate jdbc;
	private final NotificationService notifications;
	private final Clock clock;
	NotificationController(JdbcTemplate jdbc, NotificationService notifications, Clock clock) { this.jdbc = jdbc; this.notifications = notifications; this.clock = clock; }

	@GetMapping
	List<NotificationResponse> list(Authentication authentication) {
		UUID userId = UUID.fromString(authentication.getName());
		return jdbc.query("""
			select n.id, b.name, n.message, n.link, n.read_at, n.created_at
			from notifications n join brands b on b.id = n.brand_id
			where n.user_id = ? and n.created_at >= ? order by n.created_at desc, n.id
			""", (rs, row) -> new NotificationResponse(rs.getObject("id", UUID.class), rs.getString(2), rs.getString("message"), rs.getString("link"), rs.getObject("read_at", OffsetDateTime.class) != null, rs.getObject("created_at", OffsetDateTime.class).toInstant()),
			userId, OffsetDateTime.ofInstant(clock.instant().minus(java.time.Duration.ofDays(30)), ZoneOffset.UTC));
	}

	@PostMapping("/{id}/read")
	void read(Authentication authentication, @PathVariable UUID id) { notifications.markRead(UUID.fromString(authentication.getName()), id); }

	@PostMapping("/read-all")
	void readAll(Authentication authentication) { notifications.markAllRead(UUID.fromString(authentication.getName())); }

	record NotificationResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String brandName,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String message,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String link,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean read,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) java.time.Instant createdAt) {}
}
