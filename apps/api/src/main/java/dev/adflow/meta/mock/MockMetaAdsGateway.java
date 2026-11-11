package dev.adflow.meta.mock;

import dev.adflow.meta.MetaAdsGateway;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "adflow.integrations", name = "meta", havingValue = "mock")
class MockMetaAdsGateway implements MetaAdsGateway {

	@Override
	public LaunchedAd launchAd(AdDraft draft) {
		return new LaunchedAd("mock-cmp-" + UUID.randomUUID(), "mock-ad-" + UUID.randomUUID());
	}

	@Override
	public AdStatus status(String metaAdId) {
		return AdStatus.ACTIVE;
	}
}
