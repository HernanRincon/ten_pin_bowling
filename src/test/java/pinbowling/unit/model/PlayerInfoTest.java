package pinbowling.unit.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.PlayerInfo;

/**
 * Unit Tests for PlayerInfo Model
 * Tests all boundary cases for player information data
 */
@DisplayName("PlayerInfo - Model Tests")
class PlayerInfoTest {

    @Nested
    @DisplayName("PlayerInfo - Valid Cases")
    class ValidCases {

        @Test
        @DisplayName("Should create PlayerInfo with name and datetime")
        void testCreatePlayerInfo() {
            LocalDateTime now = LocalDateTime.now();
            PlayerInfo playerInfo = PlayerInfo.builder()
                    .playerName("John")
                    .dateTime(now)
                    .build();

            assertEquals("John", playerInfo.playerName());
            assertEquals(now, playerInfo.dateTime());
        }
    }

    @Nested
    @DisplayName("PlayerInfo - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: playerName = null")
        void testNullPlayerName() {
            PlayerInfo playerInfo = PlayerInfo.builder()
                    .playerName(null)
                    .dateTime(LocalDateTime.now())
                    .build();

            assertNull(playerInfo.playerName());
        }

        @Test
        @DisplayName("Boundary: playerName = empty string")
        void testEmptyPlayerName() {
            PlayerInfo playerInfo = PlayerInfo.builder()
                    .playerName("")
                    .dateTime(LocalDateTime.now())
                    .build();

            assertEquals("", playerInfo.playerName());
        }

        @Test
        @DisplayName("Boundary: playerName with spaces (should break file parsing)")
        void testPlayerNameWithSpaces() {
            PlayerInfo playerInfo = PlayerInfo.builder()
                    .playerName("John Doe")
                    .dateTime(LocalDateTime.now())
                    .build();

            assertEquals("John Doe", playerInfo.playerName());
        }

        @Test
        @DisplayName("Boundary: dateTime = null")
        void testNullDateTime() {
            PlayerInfo playerInfo = PlayerInfo.builder()
                    .playerName("John")
                    .dateTime(null)
                    .build();

            assertNull(playerInfo.dateTime());
        }

        @Test
        @DisplayName("Boundary: Case sensitivity - 'John' vs 'john'")
        void testCaseSensitivity() {
            PlayerInfo player1 = PlayerInfo.builder()
                    .playerName("John")
                    .dateTime(LocalDateTime.now())
                    .build();

            PlayerInfo player2 = PlayerInfo.builder()
                    .playerName("john")
                    .dateTime(LocalDateTime.now())
                    .build();

            assertNotEquals(player1.playerName(), player2.playerName());
        }
    }
}
