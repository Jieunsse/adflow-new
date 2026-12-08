package dev.adflow.client;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
class ClientService implements ClientTeamReader {
	private final JdbcTemplate jdbc;
	ClientService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	@Override
	public UUID teamIdForMember(UUID userId) {
		return jdbc.queryForObject("select team_id from memberships where user_id = ?", UUID.class, userId);
	}
}
