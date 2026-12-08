package dev.adflow;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

@TestPropertySource(properties = "adflow.auth.dev-login=true")
class DevLoginTests extends IntegrationTest {
	@Autowired JdbcTemplate jdbc;

	@Test
	void existingUserCanLogInAndUnknownEmailIsRejected() {
		UUID user = UUID.randomUUID();
		UUID team = UUID.randomUUID();
		jdbc.update("insert into users (id, display_name, email) values (?, '직원', 'staff@example.com')", user);
		jdbc.update("insert into teams (id, name) values (?, '팀')", team);
		jdbc.update("insert into memberships (team_id, user_id, role) values (?, ?, 'PUBLISHER')", team, user);
		String csrf = restTestClient.get().uri("/api/actuator/health").exchange().expectStatus().isOk()
				.returnResult(String.class).getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream()
				.filter(c -> c.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow().split(";", 2)[0].substring(11);
		var response = restTestClient.post().uri("/api/auth/dev-login").contentType(MediaType.APPLICATION_JSON)
				.cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).body("{\"email\":\"staff@example.com\"}")
				.exchange().expectStatus().isOk().returnResult(String.class);
		String cookie = response.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream()
				.filter(c -> c.startsWith("SESSION=")).findFirst().orElseThrow();
		assertThat(cookie).contains("HttpOnly");
		String session = cookie.split(";", 2)[0].substring(8);
		restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.name").isEqualTo("직원");
		restTestClient.post().uri("/api/auth/dev-login").contentType(MediaType.APPLICATION_JSON)
				.cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).body("{\"email\":\"missing@example.com\"}")
				.exchange().expectStatus().isUnauthorized();
	}
}
