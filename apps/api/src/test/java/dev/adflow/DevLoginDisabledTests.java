package dev.adflow;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class DevLoginDisabledTests extends IntegrationTest {
	@Test void devLoginIsUnavailableByDefault() {
		String token = restTestClient.get().uri("/api/actuator/health").exchange().expectStatus().isOk().returnResult(String.class)
				.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(c -> c.startsWith("XSRF-TOKEN="))
				.findFirst().orElseThrow().split(";", 2)[0].substring("XSRF-TOKEN=".length());
		restTestClient.post().uri("/api/auth/dev-login").contentType(MediaType.APPLICATION_JSON).cookie("XSRF-TOKEN", token)
				.header("X-XSRF-TOKEN", token).body("{\"email\":\"staff@example.com\"}").exchange().expectStatus().isNotFound();
	}
}
