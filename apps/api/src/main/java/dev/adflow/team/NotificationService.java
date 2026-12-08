package dev.adflow.team;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
	private final JdbcTemplate jdbc;
	private final Clock clock;
	public NotificationService(JdbcTemplate jdbc, Clock clock) { this.jdbc = jdbc; this.clock = clock; }

	@Transactional
	public UUID create(UUID userId, UUID brandId, String message, String link, Instant createdAt, boolean read) {
		if (!isAppLink(link)) {
			throw new IllegalArgumentException("Notification link must be an /app path");
		}
		UUID id = UUID.randomUUID();
		jdbc.update("insert into notifications (id, user_id, brand_id, message, link, read_at, created_at) values (?, ?, ?, ?, ?, ?, ?)",
				id, userId, brandId, message, link, read ? OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC) : null, OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC));
		return id;
	}

	private boolean isAppLink(String link) {
		if (link == null || link.startsWith("//") || link.contains("\\") || link.chars().anyMatch(Character::isISOControl)) return false;
		try {
			URI uri = URI.create(link);
			String path = uri.getPath();
			return uri.getScheme() == null && uri.getRawAuthority() == null && path != null
					&& (path.equals("/app") || path.startsWith("/app/")) && uri.normalize().getPath().equals(path);
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	@Transactional
	public void markRead(UUID userId, UUID id) {
		int updated = jdbc.update("update notifications set read_at = coalesce(read_at, ?) where id = ? and user_id = ?",
				OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC), id, userId);
		if (updated == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
	}

	@Transactional
	public void markAllRead(UUID userId) {
		jdbc.update("update notifications set read_at = ? where user_id = ? and read_at is null",
				OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC), userId);
	}
}
