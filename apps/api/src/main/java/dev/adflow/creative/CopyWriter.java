package dev.adflow.creative;

import java.util.List;

/** 광고 카피 생성. 1차는 {@code mock} 구현만 있다. 실제 Claude 구현은 같은 인터페이스로 갈아 끼운다. */
public interface CopyWriter {

	List<String> write(CopyBrief brief, int count);

	/** lever = 이번 실험에서 바꾸는 요소 (예: "headline-price"). */
	record CopyBrief(String productName, String lever, String tone) {}
}
