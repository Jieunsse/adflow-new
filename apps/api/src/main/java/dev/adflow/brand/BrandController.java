package dev.adflow.brand;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import dev.adflow.client.ClientTeamReader;

@RestController
@RequestMapping("/api/brands")
class BrandController {
	private final JdbcTemplate jdbc;
	private final ClientTeamReader clients;

	BrandController(JdbcTemplate jdbc, ClientTeamReader clients) { this.jdbc = jdbc; this.clients = clients; }

	@GetMapping
	List<BrandResponse> list(Authentication authentication) {
		UUID userId = UUID.fromString(authentication.getName());
		UUID teamId = clients.teamIdForMember(userId);
		return jdbc.query("""
			select b.id, b.name, c.name, b.budget_cap_krw, ba.user_id, u.display_name,
			       exists (select 1 from brand_assignees mine where mine.brand_id = b.id and mine.user_id = ?) as mine
			from brands b join clients c on c.id = b.client_id
			left join brand_assignees ba on ba.brand_id = b.id
			left join users u on u.id = ba.user_id
			where c.team_id = ? order by b.created_at, b.name, u.display_name
			""", rs -> {
			var byId = new java.util.LinkedHashMap<UUID, BrandBuilder>();
			while (rs.next()) {
				UUID id = rs.getObject("id", UUID.class);
				var brand = byId.get(id);
				if (brand == null) {
					brand = new BrandBuilder(id, rs.getString("name"), rs.getString(3), rs.getObject("budget_cap_krw", Long.class), rs.getBoolean("mine"));
					byId.put(id, brand);
				}
				UUID assigneeId = rs.getObject("user_id", UUID.class);
				if (assigneeId != null) brand.assignees.add(new Assignee(assigneeId, rs.getString("display_name")));
			}
			return byId.values().stream().map(BrandBuilder::build).toList();
		}, userId, teamId);
	}

	record Assignee(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name) {}
	record BrandResponse(
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String clientName,
			@JsonInclude(JsonInclude.Include.ALWAYS) @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) Long budgetCap,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<Assignee> assignees,
			@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean mine) {}
	static class BrandBuilder {
		final UUID id; final String name; final String clientName; final Long budgetCap; final boolean mine; final List<Assignee> assignees = new java.util.ArrayList<>();
		BrandBuilder(UUID id, String name, String clientName, Long budgetCap, boolean mine) { this.id = id; this.name = name; this.clientName = clientName; this.budgetCap = budgetCap; this.mine = mine; }
		BrandResponse build() { return new BrandResponse(id, name, clientName, budgetCap, List.copyOf(assignees), mine); }
	}
}
