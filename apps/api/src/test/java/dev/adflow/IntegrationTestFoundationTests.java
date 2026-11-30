package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IntegrationTestFoundationTests extends IntegrationTest {

	@Autowired JdbcTemplate jdbc;
	@Autowired Clock applicationClock;

	@Test
	@Order(1)
	void leavesWorkspaceForFollowingTestToClean() {
		jdbc.update("insert into workspaces (id, name) values (?, ?)", UUID.randomUUID(), "test");
		jdbc.update("insert into users (id, display_name) values (?, ?)", UUID.randomUUID(), "test");
	}

	@Test
	@Order(2)
	void startsWithEveryTableEmpty() {
		assertThat(jdbc.queryForList("select tablename from pg_tables where schemaname = 'public' and tablename <> 'flyway_schema_history'", String.class))
				.allSatisfy(table -> assertThat(jdbc.queryForObject("select count(*) from \"" + table + "\"", Long.class)).isZero());
	}

	@Test
	@Order(3)
	void callsHealthOverHttp() {
		restTestClient.get().uri("/api/actuator/health").exchange()
				.expectStatus().isOk()
				.expectBody().jsonPath("$.status").isEqualTo("UP");
	}

	@Test
	@Order(4)
	void advancesApplicationClock() {
		assertThat(applicationClock).isSameAs(testClock);
		Instant before = applicationClock.instant();
		Clock seoulClock = applicationClock.withZone(java.time.ZoneId.of("Asia/Seoul"));
		testClock.advanceBy(java.time.Duration.ofHours(1));
		assertThat(applicationClock.instant()).isEqualTo(before.plus(java.time.Duration.ofHours(1)));
		assertThat(seoulClock.instant()).isEqualTo(before.plus(java.time.Duration.ofHours(1)));
	}
}
