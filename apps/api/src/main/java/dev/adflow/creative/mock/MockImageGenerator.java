package dev.adflow.creative.mock;

import dev.adflow.creative.ImageGenerator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "adflow.integrations", name = "ai", havingValue = "mock")
class MockImageGenerator implements ImageGenerator {

	@Override
	public String generate(String prompt) {
		return "/samples/creative-" + Math.floorMod(prompt.hashCode(), 4) + ".jpg";
	}
}
