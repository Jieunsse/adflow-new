package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.adflow.team.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;

@TestPropertySource(properties = "adflow.auth.dev-login=true")
class NotificationTests extends IntegrationTest {
	@Autowired NotificationService notifications;
	@Autowired JdbcTemplate jdbc;
	private final ObjectMapper json = new ObjectMapper();

	@Test
	void listsOnlyRecipientNotificationsIncludingTheThirtyDayBoundaryInNewestFirstOrder() throws Exception {
		String session = demoSession();
		jdbc.update("delete from notifications");
		UUID lead = jdbc.queryForObject("select user_id from memberships where role = 'TEAM_LEAD'", UUID.class);
		UUID other = jdbc.queryForObject("select user_id from memberships where role = 'PUBLISHER'", UUID.class);
		UUID brand = jdbc.queryForObject("select id from brands where name = '모모커피'", UUID.class);
		var now = testClock.instant();
		notifications.create(lead, brand, "경계", "/app", now.minus(Duration.ofDays(30)), false);
		notifications.create(lead, brand, "최신", "/app/approvals", now, true);
		notifications.create(lead, brand, "만료", "/app", now.minus(Duration.ofDays(30)).minusSeconds(1), false);
		notifications.create(other, brand, "다른 사람", "/app", now, false);
		JsonNode body = json.readTree(restTestClient.get().uri("/api/notifications").cookie("SESSION", session)
				.exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(body.size()).isEqualTo(2);
		assertThat(body.get(0).get("message").asText()).isEqualTo("최신");
		assertThat(body.get(0).get("id").asText()).isNotBlank();
		assertThat(body.get(0).get("createdAt").asText()).isEqualTo(now.toString());
		assertThat(body.get(0).get("brandName").asText()).isEqualTo("모모커피");
		assertThat(body.get(0).get("link").asText()).isEqualTo("/app/approvals");
		assertThat(body.get(0).get("read").asBoolean()).isTrue();
		assertThat(body.get(1).get("message").asText()).isEqualTo("경계");
		assertThat(body.get(1).get("read").asBoolean()).isFalse();
	}

	@Test
	void marksOnlyOwnedNotificationsAndIsIdempotent() throws Exception {
		String session = demoSession();
		jdbc.update("delete from notifications");
		UUID lead = jdbc.queryForObject("select user_id from memberships where role = 'TEAM_LEAD'", UUID.class);
		UUID other = jdbc.queryForObject("select user_id from memberships where role = 'PUBLISHER'", UUID.class);
		UUID brand = jdbc.queryForObject("select id from brands where name = '모모커피'", UUID.class);
		UUID own = notifications.create(lead, brand, "내 것", "/app", testClock.instant(), false);
		notifications.create(lead, brand, "다른 내 것", "/app", testClock.instant().minusSeconds(1), false);
		UUID theirs = notifications.create(other, brand, "남의 것", "/app", testClock.instant(), false);
		String csrf = csrfToken(session);
		restTestClient.post().uri("/api/notifications/{id}/read", own).cookie("SESSION", session).cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).exchange().expectStatus().isOk();
		JsonNode afterOne = json.readTree(restTestClient.get().uri("/api/notifications").cookie("SESSION", session).exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(afterOne.get(0).get("read").asBoolean()).isTrue();
		assertThat(afterOne.get(1).get("read").asBoolean()).isFalse();
		restTestClient.post().uri("/api/notifications/{id}/read", own).cookie("SESSION", session).cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).exchange().expectStatus().isOk();
		restTestClient.post().uri("/api/notifications/{id}/read", theirs).cookie("SESSION", session).cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).exchange().expectStatus().isNotFound();
		restTestClient.post().uri("/api/notifications/read-all").cookie("SESSION", session).cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).exchange().expectStatus().isOk();
		restTestClient.post().uri("/api/notifications/read-all").cookie("SESSION", session).cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf).exchange().expectStatus().isOk();
		JsonNode ownNotifications = json.readTree(restTestClient.get().uri("/api/notifications").cookie("SESSION", session)
				.exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(ownNotifications.get(0).get("read").asBoolean()).isTrue();
		assertThat(ownNotifications.get(1).get("read").asBoolean()).isTrue();
		jdbc.update("update users set email = 'publisher@example.com' where id = ?", other);
		String otherSession = loginAs("publisher@example.com", csrf);
		JsonNode otherNotifications = json.readTree(restTestClient.get().uri("/api/notifications").cookie("SESSION", otherSession)
				.exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(otherNotifications.size()).isEqualTo(1);
		assertThat(otherNotifications.get(0).get("message").asText()).isEqualTo("남의 것");
		assertThat(otherNotifications.get(0).get("read").asBoolean()).isFalse();
	}

	@Test
	void rejectsExternalLinksBeforeSaving() throws Exception {
		String session = demoSession();
		UUID lead = jdbc.queryForObject("select user_id from memberships where role = 'TEAM_LEAD'", UUID.class);
		UUID brand = jdbc.queryForObject("select id from brands where name = '모모커피'", UUID.class);
		for (String link : new String[] {"https://example.com", "//evil.com", "/app\\\\evil"}) {
			assertThrows(IllegalArgumentException.class, () -> notifications.create(lead, brand, "bad", link, testClock.instant(), false));
		}
		JsonNode body = json.readTree(restTestClient.get().uri("/api/notifications").cookie("SESSION", session).exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(body.size()).isEqualTo(3);
	}

	private String loginAs(String email, String csrf) {
		return restTestClient.post().uri("/api/auth/dev-login").contentType(MediaType.APPLICATION_JSON).cookie("XSRF-TOKEN", csrf)
				.header("X-XSRF-TOKEN", csrf).body("{\"email\":\"" + email + "\"}").exchange().expectStatus().isOk()
				.returnResult(String.class).getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(c -> c.startsWith("SESSION="))
				.findFirst().orElseThrow().split(";", 2)[0].substring("SESSION=".length());
	}

	private String demoSession() {
		String csrf = restTestClient.get().uri("/api/actuator/health").exchange().expectStatus().isOk()
				.returnResult(String.class).getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream()
				.filter(cookie -> cookie.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow().split(";", 2)[0].substring("XSRF-TOKEN=".length());
		var started = restTestClient.post().uri("/api/demo/start").cookie("XSRF-TOKEN", csrf).header("X-XSRF-TOKEN", csrf)
				.exchange().expectStatus().isOk().returnResult(String.class);
		return started.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(cookie -> cookie.startsWith("SESSION="))
				.findFirst().orElseThrow().split(";", 2)[0].substring("SESSION=".length());
	}

	private String csrfToken(String session) {
		return restTestClient.get().uri("/api/actuator/health").cookie("SESSION", session).exchange().expectStatus().isOk()
				.returnResult(String.class).getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream()
				.filter(cookie -> cookie.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow().split(";", 2)[0].substring("XSRF-TOKEN=".length());
	}
}
