package pinbowling.model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PlayerInfo(String playerName, LocalDateTime dateTime) {
}
