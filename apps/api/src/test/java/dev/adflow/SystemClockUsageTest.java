package dev.adflow;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import org.junit.jupiter.api.Test;

class SystemClockUsageTest {

	@Test
	void appCodeUsesInjectedClock() {
		for (JavaClass type : new ClassFileImporter().importPath("build/classes/java/main")) {
			for (JavaMethodCall call : type.getMethodCallsFromSelf()) {
				assertThat(isForbidden(call.getTarget().getOwner().getName(), call.getTarget().getName(),
						call.getTarget().getRawParameterTypes().isEmpty())).as(call.getDescription()).isFalse();
			}
			for (var reference : type.getMethodReferencesFromSelf()) {
				assertThat(isForbidden(reference.getTarget().getOwner().getName(), reference.getTarget().getName(),
						reference.getTarget().getRawParameterTypes().isEmpty())).as(reference.getDescription()).isFalse();
			}
		}
	}

	private boolean isForbidden(String owner, String name, boolean noParameters) {
		return name.equals("now") && noParameters
				&& java.util.Set.of("java.time.Instant", "java.time.LocalDateTime", "java.time.LocalDate",
						"java.time.OffsetDateTime", "java.time.ZonedDateTime").contains(owner)
				|| owner.equals("java.lang.System") && name.equals("currentTimeMillis");
	}
}
