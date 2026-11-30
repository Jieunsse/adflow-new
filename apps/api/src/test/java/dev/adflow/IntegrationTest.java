package dev.adflow;

import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;

@Tag("docker")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import({TestcontainersConfiguration.class, TestClockConfiguration.class})
abstract class IntegrationTest {
	@Autowired protected RestTestClient restTestClient;
	@Autowired protected AdjustableClock testClock;
	@Autowired private JdbcTemplate jdbc;

	@BeforeEach
	void resetDatabaseAndClock() {
		String tables = jdbc.queryForList("select tablename from pg_tables where schemaname = 'public' and tablename <> 'flyway_schema_history'", String.class)
				.stream().map(table -> "\"" + table + "\"").collect(Collectors.joining(", "));
		if (!tables.isEmpty()) jdbc.execute("TRUNCATE TABLE " + tables + " CASCADE");
		testClock.reset();
	}
}
