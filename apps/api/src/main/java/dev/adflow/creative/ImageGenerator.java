package dev.adflow.creative;

/** 광고 이미지 생성. 반환값은 저장된 이미지의 주소다. */
public interface ImageGenerator {

	String generate(String prompt);
}
