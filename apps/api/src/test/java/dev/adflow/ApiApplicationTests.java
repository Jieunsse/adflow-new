package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;

import dev.adflow.creative.CopyWriter;
import dev.adflow.meta.MetaAdsGateway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Flyway 스키마가 실제 Postgres 에 적용되고, 목업 연동이 연결되는지 확인한다. Docker 가 필요하다. */
@Tag("docker")
@SpringBootTest
@Import(ApiApplicationTests.Containers.class)
class ApiApplicationTests {

	@TestConfiguration(proxyBeanMethods = false)
	static class Containers {
		@Bean
		@ServiceConnection
		PostgreSQLContainer postgres() {
			return new PostgreSQLContainer("postgres:17-alpine");
		}
	}

	@Autowired MetaAdsGateway meta;
	@Autowired CopyWriter copyWriter;

	@Test
	void bootsWithMockIntegrations() {
		assertThat(meta.launchAd(new MetaAdsGateway.AdDraft("v1", "카피", null, 10_000)).metaAdId())
				.startsWith("mock-ad-");
		assertThat(copyWriter.write(new CopyWriter.CopyBrief("텀블러", "headline-price", null), 2)).hasSize(2);
	}
}
