package dev.adflow;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

class AdjustableClock extends Clock {
	private final AtomicReference<Instant> instant = new AtomicReference<>(Instant.parse("2026-01-01T00:00:00Z"));

	void reset() {
		instant.set(Instant.parse("2026-01-01T00:00:00Z"));
	}

	void advanceBy(Duration duration) {
		instant.updateAndGet(current -> current.plus(duration));
	}

	@Override
	public ZoneId getZone() {
		return ZoneOffset.UTC;
	}

	@Override
	public Clock withZone(ZoneId zone) {
		return new Clock() {
			@Override
			public ZoneId getZone() {
				return zone;
			}

			@Override
			public Clock withZone(ZoneId newZone) {
				return AdjustableClock.this.withZone(newZone);
			}

			@Override
			public Instant instant() {
				return AdjustableClock.this.instant();
			}
		};
	}

	@Override
	public Instant instant() {
		return instant.get();
	}
}
