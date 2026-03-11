package pinbowling.unit.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.PlayerInfo;
import pinbowling.model.PlayerThrows;

/**
 * Unit Tests for PlayerThrows Model
 * Tests all boundary cases and valid scenarios for player throw data
 */
@DisplayName("PlayerThrows - Model Tests")
class PlayerThrowsTest {

    private PlayerInfo playerInfo;
    private PlayerThrows playerThrows;

    @BeforeEach
    void setUp() {
        playerInfo = PlayerInfo.builder()
                .playerName("TestPlayer")
                .dateTime(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("PlayerThrows - Valid Cases")
    class ValidCases {

        @Test
        @DisplayName("Should create PlayerThrows with numeric fallen pins")
        void testCreateWithNumericPins() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("5")
                    .isValid(true)
                    .build();

            assertEquals(1, playerThrows.getThrowId());
            assertEquals("5", playerThrows.getFallenPines());
            assertTrue(playerThrows.isValid());
            assertEquals("TestPlayer", playerThrows.getPlayerName());
        }

        @Test
        @DisplayName("Should handle zero pins")
        void testZeroPins() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("0")
                    .isValid(true)
                    .build();

            assertEquals("0", playerThrows.getFallenPines());
            assertTrue(playerThrows.isValid());
        }

        @Test
        @DisplayName("Should handle maximum 10 pins")
        void testTenPins() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("10")
                    .isValid(true)
                    .build();

            assertEquals("10", playerThrows.getFallenPines());
            assertTrue(playerThrows.isValid());
        }

        @Test
        @DisplayName("Should handle strike 'X' as invalid numeric but valid special")
        void testStrikeX() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("X")
                    .isValid(false)
                    .build();

            assertEquals("X", playerThrows.getFallenPines());
            assertFalse(playerThrows.isValid());
        }
    }

    @Nested
    @DisplayName("PlayerThrows - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: fallenPines = null should not throw in builder")
        void testNullFallenPines() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines(null)
                    .isValid(false)
                    .build();

            assertNull(playerThrows.getFallenPines());
        }

        @Test
        @DisplayName("Boundary: fallenPines = empty string")
        void testEmptyFallenPines() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("")
                    .isValid(false)
                    .build();

            assertEquals("", playerThrows.getFallenPines());
        }

        @Test
        @DisplayName("Boundary: fallenPines with lowercase 'x'")
        void testLowercaseStrike() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("x")
                    .isValid(false)
                    .build();

            assertEquals("x", playerThrows.getFallenPines());
        }

        @Test
        @DisplayName("Boundary: fallenPines with foul 'F'")
        void testFoulF() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(playerInfo)
                    .fallenPines("F")
                    .isValid(false)
                    .build();

            assertEquals("F", playerThrows.getFallenPines());
            assertFalse(playerThrows.isValid());
        }

        @Test
        @DisplayName("Boundary: throwId = 0 (minimum)")
        void testThrowIdZero() {
            playerThrows = PlayerThrows.builder()
                    .throwId(0)
                    .player(playerInfo)
                    .fallenPines("5")
                    .isValid(true)
                    .build();

            assertEquals(0, playerThrows.getThrowId());
        }

        @Test
        @DisplayName("Boundary: throwId = negative value")
        void testNegativeThrowId() {
            playerThrows = PlayerThrows.builder()
                    .throwId(-1)
                    .player(playerInfo)
                    .fallenPines("5")
                    .isValid(true)
                    .build();

            assertEquals(-1, playerThrows.getThrowId());
        }

        @Test
        @DisplayName("Boundary: player = null should not throw in builder")
        void testNullPlayer() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(null)
                    .fallenPines("5")
                    .isValid(true)
                    .build();

            assertNull(playerThrows.getPlayer());
        }

        @Test
        @DisplayName("Boundary: getPlayerName() throws NPE when player is null")
        void testGetPlayerNameWithNullPlayer() {
            playerThrows = PlayerThrows.builder()
                    .throwId(1)
                    .player(null)
                    .fallenPines("5")
                    .isValid(true)
                    .build();

            assertThrows(NullPointerException.class, playerThrows::getPlayerName);
        }
    }
}

