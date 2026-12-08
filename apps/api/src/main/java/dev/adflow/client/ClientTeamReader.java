package dev.adflow.client;

import java.util.UUID;

public interface ClientTeamReader {
	UUID teamIdForMember(UUID userId);
}
