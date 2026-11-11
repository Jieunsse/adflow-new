package dev.adflow.meta;

/** 광고별 누적 성과. 실제 계정은 Meta Insights, 샌드박스·데모는 시뮬레이터가 채운다. */
public interface PerformanceSource {

	AdMetrics cumulative(String metaAdId);

	record AdMetrics(long impressions, long clicks, long purchases, long spendKrw) {}
}
