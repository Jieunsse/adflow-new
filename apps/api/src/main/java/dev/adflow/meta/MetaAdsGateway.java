package dev.adflow.meta;

/** Meta 광고 게재 창구. 1차는 {@code mock} 구현만 있다. 실제 Marketing API 구현은 같은 인터페이스로 갈아 끼운다. */
public interface MetaAdsGateway {

	LaunchedAd launchAd(AdDraft draft);

	AdStatus status(String metaAdId);

	record AdDraft(String variantId, String copy, String imageUrl, long dailyBudgetKrw) {}

	record LaunchedAd(String metaCampaignId, String metaAdId) {}

	enum AdStatus { ACTIVE, PAUSED, REJECTED }
}
