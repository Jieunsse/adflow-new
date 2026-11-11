package dev.adflow.meta.mock;

import dev.adflow.meta.PerformanceSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "adflow.integrations", name = "meta", havingValue = "mock")
class MockPerformanceSource implements PerformanceSource {

	// shortcut: 늘 0 을 돌려준다. 시간에 따라 숫자를 만드는 성과 시뮬레이터는 실험·데모 기능을 만들 때 이 자리에 넣는다.
	@Override
	public AdMetrics cumulative(String metaAdId) {
		return new AdMetrics(0, 0, 0, 0);
	}
}
