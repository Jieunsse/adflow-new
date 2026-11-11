package dev.adflow.creative.mock;

import dev.adflow.creative.CopyWriter;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "adflow.integrations", name = "ai", havingValue = "mock")
class MockCopyWriter implements CopyWriter {

	@Override
	public List<String> write(CopyBrief brief, int count) {
		return IntStream.rangeClosed(1, count)
				.mapToObj(i -> "[%s] %s 카피 후보 %d".formatted(brief.lever(), brief.productName(), i))
				.toList();
	}
}
