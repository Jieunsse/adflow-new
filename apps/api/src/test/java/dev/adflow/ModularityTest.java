package dev.adflow;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** 모듈이 다른 모듈의 내부 패키지(예: meta.mock)를 참조하면 실패한다. */
class ModularityTest {

	@Test
	void modulesRespectBoundaries() {
		ApplicationModules.of(ApiApplication.class).verify();
	}
}
