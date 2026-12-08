package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import java.util.UUID;
import java.util.Map;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;

@TestPropertySource(properties = "adflow.auth.dev-login=true")
class TeamSessionTests extends IntegrationTest {
	@Autowired JdbcTemplate jdbc;
	private final ObjectMapper objectMapper = new ObjectMapper();
	@Test
	void requiresAuthenticationButLeavesHealthPublic() {
		restTestClient.get().uri("/api/me").exchange().expectStatus().isUnauthorized();
		restTestClient.post().uri("/api/notifications/read-all").exchange().expectStatus().isUnauthorized();
		restTestClient.get().uri("/api/actuator/health").exchange().expectStatus().isOk();
	}

	@Test
	void listsOnlyTheCurrentTeamsBrandsWithAssignees() throws Exception {
		String token = csrfToken(null);
		var started = startDemo(token);
		String session = sessionValue(sessionCookie(started.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
		Set<String> firstTeamBrands = assertTeamBrands(session, Set.of("모모커피", "오늘의꽃", "하루공방"), false, false);
		var second = startDemo(csrfToken(null));
		String secondSession = sessionValue(sessionCookie(second.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
		Set<String> secondTeamBrands = assertTeamBrands(secondSession, Set.of("모모커피", "오늘의꽃", "하루공방"), false, false);
		assertThat(secondTeamBrands).hasSize(4).doesNotContainAnyElementsOf(firstTeamBrands);
	}

	@Test
	void publisherSeesEveryTeamBrandAndMineOnlyMarksAssignedBrands() throws Exception {
		String token = csrfToken(null);
		var started = startDemo(token);
		String session = sessionValue(sessionCookie(started.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
		UUID publisherId = jdbc.queryForObject("select user_id from memberships where role = 'PUBLISHER'", UUID.class);
		jdbc.update("update users set email = 'publisher@example.com' where id = ?", publisherId);
		session = loginAs("publisher@example.com", token);
		restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange().expectStatus().isOk().expectBody().jsonPath("$.name").isEqualTo("박서준");
		UUID reviewerBrand = jdbc.queryForObject("select id from brands where name = '모모커피'", UUID.class);
		jdbc.update("delete from brand_assignees where brand_id = (select id from brands where name = '하루공방')");
		assertTeamBrands(session, Set.of("오늘의꽃", "숲속베이커리"), false, true);
		assertAssigneeIsCurrentMember(session, "오늘의꽃", "박서준");
		UUID reviewerId = UUID.randomUUID();
		UUID teamUuid = jdbc.queryForObject("select team_id from memberships where role = 'PUBLISHER'", UUID.class);
		jdbc.update("insert into users (id, display_name, email, guest) values (?, '검토자', 'reviewer@example.com', true)", reviewerId);
		jdbc.update("insert into memberships (team_id, user_id, role) values (?, ?, 'REVIEWER')", teamUuid, reviewerId);
		jdbc.update("insert into brand_assignees (brand_id, user_id) values (?, ?)", reviewerBrand, reviewerId);
		session = loginAs("reviewer@example.com", token);
		assertTeamBrands(session, Set.of("모모커피"), true, true);
		assertAssigneeIsCurrentMember(session, "모모커피", "검토자");
		jdbc.update("delete from brand_assignees where user_id = ?", reviewerId);
		assertTeamBrands(session, Set.of(), false, true);
	}

	private void assertAssigneeIsCurrentMember(String session, String brandName, String name) throws Exception {
		JsonNode me = objectMapper.readTree(restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		JsonNode brands = objectMapper.readTree(restTestClient.get().uri("/api/brands").cookie("SESSION", session).exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		boolean found = false;
		for (JsonNode brand : brands) if (brandName.equals(brand.get("name").asText())) for (JsonNode assignee : brand.get("assignees"))
			if (name.equals(assignee.get("name").asText())) { assertThat(assignee.get("id").asText()).isEqualTo(me.get("id").asText()); found = true; }
		assertThat(found).isTrue();
	}

	private String loginAs(String email, String csrf) {
		var response = restTestClient.post().uri("/api/auth/dev-login").contentType(MediaType.APPLICATION_JSON).cookie("XSRF-TOKEN", csrf)
				.header("X-XSRF-TOKEN", csrf).body("{\"email\":\"" + email + "\"}").exchange().expectStatus().isOk().returnResult(String.class);
		return sessionValue(sessionCookie(response.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
	}

	@Test
	void startsDemoSessionAndReturnsCurrentMember() throws Exception {
		String token = csrfToken(null);
		var started = startDemo(token);
		String cookie = sessionCookie(started.getResponseHeaders().get(HttpHeaders.SET_COOKIE));
		assertThat(cookie).contains("HttpOnly").contains("SameSite=Lax");
		restTestClient.get().uri("/api/me").cookie("SESSION", sessionValue(cookie)).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.id").exists().jsonPath("$.name").isEqualTo("김지은")
				.jsonPath("$.role").isEqualTo("TEAM_LEAD").jsonPath("$.team.id").exists()
				.jsonPath("$.team.name").exists().jsonPath("$.team.demo").isEqualTo(true).jsonPath("$.lastSeenAt").exists();
	}

	@Test
	void reusesTheCurrentDemoTeam() throws Exception {
		String token = csrfToken(null);
		var started = startDemo(token);
		String session = sessionValue(sessionCookie(started.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
		String before = teamId(session);
		restTestClient.post().uri("/api/demo/start").cookie("SESSION", session).cookie("XSRF-TOKEN", token)
				.header("X-XSRF-TOKEN", token).exchange().expectStatus().isOk();
		String after = teamId(session);
		assertThat(after).isEqualTo(before);
	}

	@Test
	void recordsLastSeenUsingTheApplicationClock() throws Exception {
		String token = csrfToken(null);
		var started = startDemo(token);
		String session = sessionValue(sessionCookie(started.getResponseHeaders().get(HttpHeaders.SET_COOKIE)));
		restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange().expectStatus().isOk();
		Instant next = testClock.instant().plus(Duration.ofHours(1));
		testClock.advanceBy(Duration.ofHours(1));
		restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange()
				.expectStatus().isOk().expectBody().jsonPath("$.lastSeenAt").isEqualTo(next.toString());
	}

	private org.springframework.test.web.servlet.client.EntityExchangeResult<String> startDemo(String token) {
		return restTestClient.post().uri("/api/demo/start").cookie("XSRF-TOKEN", token).header("X-XSRF-TOKEN", token)
				.exchange().expectStatus().isOk().returnResult(String.class);
	}

	private String sessionCookie(java.util.List<String> cookies) {
		return cookies.stream().filter(value -> value.startsWith("SESSION=")).findFirst().orElseThrow();
	}

	private String sessionValue(String cookie) { return cookie.split(";", 2)[0].substring("SESSION=".length()); }

	private String teamId(String session) {
		var id = new AtomicReference<String>();
		restTestClient.get().uri("/api/me").cookie("SESSION", session).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.team.id").value(value -> id.set(value.toString()));
		return id.get();
	}

	private Set<String> assertTeamBrands(String session, Set<String> mine, boolean reviewerAdded, boolean hariUnassigned) throws Exception {
		JsonNode response = objectMapper.readTree(restTestClient.get().uri("/api/brands").cookie("SESSION", session)
				.exchange().expectStatus().isOk().returnResult(String.class).getResponseBody());
		assertThat(response.size()).isEqualTo(4);
		Set<String> actualIds = new java.util.HashSet<>();
		Map<String, JsonNode> byName = new java.util.HashMap<>();
		response.forEach(brand -> {
			actualIds.add(brand.get("id").asText());
			byName.put(brand.get("name").asText(), brand);
		});
		assertThat(byName.keySet()).containsExactlyInAnyOrder("모모커피", "숲속베이커리", "오늘의꽃", "하루공방");
		Map<String, String> clients = Map.of("모모커피", "모모컴퍼니", "하루공방", "모모컴퍼니", "오늘의꽃", "하루생활", "숲속베이커리", "하루생활");
		Map<String, Set<String>> expectedAssignees = Map.of(
				"모모커피", reviewerAdded ? Set.of("김지은", "검토자") : Set.of("김지은"),
				"하루공방", hariUnassigned ? Set.of() : Set.of("김지은"),
				"오늘의꽃", Set.of("김지은", "박서준"), "숲속베이커리", Set.of("박서준"));
		for (String name : clients.keySet()) {
			JsonNode brand = byName.get(name);
			assertThat(brand.get("clientName").asText()).isEqualTo(clients.get(name));
			assertThat(brand.get("budgetCap").asLong()).isEqualTo(1_000_000);
			assertThat(brand.get("mine").asBoolean()).isEqualTo(mine.contains(name));
			JsonNode actualAssignees = brand.get("assignees");
			Set<String> returnedAssignees = new java.util.HashSet<>();
			actualAssignees.forEach(assignee -> { assertThat(UUID.fromString(assignee.get("id").asText())).isNotNull(); returnedAssignees.add(assignee.get("name").asText()); });
			assertThat(returnedAssignees).isEqualTo(expectedAssignees.get(name));
		}
		return actualIds;
	}

	@Test
	void requiresCsrfForAnonymousDemoStart() {
		String value = csrfToken(null);
		restTestClient.post().uri("/api/demo/start").exchange().expectStatus().isForbidden();
		restTestClient.post().uri("/api/demo/start").cookie("XSRF-TOKEN", value).header("X-XSRF-TOKEN", value)
				.exchange().expectStatus().isOk();
	}

	@Test
	void requiresCsrfForLoggedInDemoStart() {
		String value = csrfToken(null);
		var start = restTestClient.post().uri("/api/demo/start").cookie("XSRF-TOKEN", value).header("X-XSRF-TOKEN", value)
				.exchange().expectStatus().isOk().returnResult(String.class);
		String sessionCookie = start.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(cookie -> cookie.startsWith("SESSION=")).findFirst().orElseThrow();
		String session = sessionCookie.split(";", 2)[0].substring("SESSION=".length());
		restTestClient.post().uri("/api/demo/start").cookie("SESSION", session).exchange().expectStatus().isForbidden();
		restTestClient.post().uri("/api/demo/start").cookie("SESSION", session).cookie("XSRF-TOKEN", value)
				.header("X-XSRF-TOKEN", value).exchange().expectStatus().isOk();
	}

	private String csrfToken(String session) {
		var request = restTestClient.get().uri("/api/actuator/health");
		if (session != null) request.cookie("SESSION", session);
		var health = request.exchange().expectStatus().isOk().returnResult(String.class);
		String csrfCookie = health.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream()
				.filter(cookie -> cookie.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow();
		return csrfCookie.split(";", 2)[0].substring("XSRF-TOKEN=".length());
	}
}
