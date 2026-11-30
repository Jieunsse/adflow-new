package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

class OpenApiContractTests extends IntegrationTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void matchesGeneratedContract() throws Exception {
		String response = restTestClient.get().uri("/api/openapi").exchange()
				.expectStatus().isOk()
				.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
				.expectBody(String.class).returnResult().getResponseBody();
		ObjectNode actual = (ObjectNode) objectMapper.readTree(response);
		ObjectNode expected = (ObjectNode) objectMapper.readTree(Files.readString(Path.of("../../packages/contracts/openapi.json")));
		actual.remove("servers");
		expected.remove("servers");

		assertThat(actual).as("API 계약이 달라요. pnpm contracts:generate로 다시 만드세요").isEqualTo(expected);
	}
}
