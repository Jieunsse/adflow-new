package dev.adflow.team;

import java.util.Arrays;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoleAccess {
	private final JdbcTemplate jdbc;
	public RoleAccess(JdbcTemplate jdbc) { this.jdbc = jdbc; }
	public void require(UUID userId, String... roles) {
		var found = jdbc.query("select role from memberships where user_id = ?", (rs, row) -> rs.getString(1), userId);
		if (found.isEmpty() || !Arrays.asList(roles).contains(found.getFirst())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
	}
}
