package dev.adflow.brand;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BrandAccess {
	private final JdbcTemplate jdbc;
	public BrandAccess(JdbcTemplate jdbc) { this.jdbc = jdbc; }
	public void requireWrite(UUID brandId) {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated() || authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		UUID userId = UUID.fromString(authentication.getName());
		var allowed = jdbc.query("""
			select m.role = 'TEAM_LEAD' or exists
			  (select 1 from brand_assignees a where a.brand_id = b.id and a.user_id = m.user_id)
			from brands b join clients c on c.id = b.client_id
			join memberships m on m.team_id = c.team_id and m.user_id = ? where b.id = ?
			""", (rs, row) -> rs.getBoolean(1), userId, brandId);
		if (allowed.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		if (!allowed.getFirst()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
	}
}
