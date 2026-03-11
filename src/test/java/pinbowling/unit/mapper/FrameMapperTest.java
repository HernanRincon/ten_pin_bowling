package pinbowling.unit.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.Frame;
import pinbowling.model.PlayerInfo;
import pinbowling.model.PlayerThrows;

/**
 * Comprehensive Unit Tests for Frame Mapper
 * Tests the gameMapperToFrames method with boundary cases
 * Maps player throws to frames using bowling game logic
 */
@DisplayName("FrameMapper - Frame Creation Tests")
class FrameMapperTest {

    private Frame frameMapper;

    @BeforeEach
    void setUp() {
        frameMapper = Frame.builder().build();
    }

    @Nested
    @DisplayName("FrameMapper - Perfect Game")
    class PerfectGameMapping {

        @Test
        @DisplayName("Should map perfect game (12 throws) to 10 frames")
        void testMapPerfectGame() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = createPerfectGameThrows();

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(10, result.get("player").size());
            // First 9 frames should be strikes (1 throw each)
            for (int i = 0; i < 9; i++) {
                assertTrue(result.get("player").get(i).isStrike());
                assertEquals(1, result.get("player").get(i).getPointsPerBall().size());
            }
            // Tenth frame should have 3 throws
            assertEquals(3, result.get("player").get(9).getPointsPerBall().size());
        }

        private Map<String, List<PlayerThrows>> createPerfectGameThrows() {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // 12 strikes for perfect game
            for (int i = 0; i < 12; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("10")
                        .isValid(true)
                        .build());
            }

            players.put("player", throws_);
            return players;
        }
    }

    @Nested
    @DisplayName("FrameMapper - Gutter Game")
    class GutterGameMapping {

        @Test
        @DisplayName("Should map gutter game (20 throws) to 10 frames")
        void testMapGutterGame() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = createGutterGameThrows();

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(10, result.get("player").size());
            // All frames should have 2 throws
            for (int i = 0; i < 10; i++) {
                assertEquals(2, result.get("player").get(i).getPointsPerBall().size());
                assertFalse(result.get("player").get(i).isStrike());
            }
        }

        private Map<String, List<PlayerThrows>> createGutterGameThrows() {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // 20 zeros for gutter game
            for (int i = 0; i < 20; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("0")
                        .isValid(true)
                        .build());
            }

            players.put("player", throws_);
            return players;
        }
    }

    @Nested
    @DisplayName("FrameMapper - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: Empty players map")
        void testEmptyPlayersMap() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Boundary: Too few throws causes IndexOutOfBoundsException")
        void testTooFewThrows() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // Only 5 throws (need at least 12 for perfect or 20+ for gutter)
            for (int i = 0; i < 5; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("5")
                        .isValid(true)
                        .build());
            }

            players.put("player", throws_);

            assertThrows(IndexOutOfBoundsException.class, () -> frameMapper.gameMapperToFrames(players));
        }

        @Test
        @DisplayName("Boundary: Exactly 10 frames with all strikes")
        void testExactlyTenFramesWithStrikes() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // 12 strikes for perfect game
            for (int i = 0; i < 12; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("10")
                        .isValid(true)
                        .build());
            }

            players.put("player", throws_);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(10, result.get("player").size());
        }

        @Test
        @DisplayName("Boundary: Mixed strikes and spares")
        void testMixedStrikesAndSpares() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // Strike, Spare, Strike, Spare, etc.
            throws_.add(PlayerThrows.builder().throwId(1).player(player).fallenPines("10").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(2).player(player).fallenPines("5").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(3).player(player).fallenPines("5").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(4).player(player).fallenPines("10").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(5).player(player).fallenPines("3").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(6).player(player).fallenPines("7").isValid(true).build());

            // Fill rest with zeros
            for (int i = 7; i <= 21; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i)
                        .player(player)
                        .fallenPines("0")
                        .isValid(true)
                        .build());
            }

            players.put("player", throws_);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(10, result.get("player").size());
            assertTrue(result.get("player").get(0).isStrike());
            assertFalse(result.get("player").get(1).isStrike());
        }

        @Test
        @DisplayName("Boundary: Tenth frame special handling with 3 throws")
        void testTenthFrameWithThreeThrows() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // 9 frames of zeros, then 3 strikes in 10th frame
            for (int i = 0; i < 18; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("0")
                        .isValid(true)
                        .build());
            }

            // Tenth frame: 3 strikes
            throws_.add(PlayerThrows.builder().throwId(19).player(player).fallenPines("10").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(20).player(player).fallenPines("10").isValid(true).build());
            throws_.add(PlayerThrows.builder().throwId(21).player(player).fallenPines("10").isValid(true).build());

            players.put("player", throws_);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            Frame tenthFrame = result.get("player").get(9);
            assertEquals(3, tenthFrame.getPointsPerBall().size());
            assertTrue(tenthFrame.isStrike());
        }

        @Test
        @DisplayName("Boundary: Non-numeric strike 'X' in tenth frame")
        void testNonNumericStrikeInTenthFrame() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // 18 zeros, then X X X in tenth frame
            for (int i = 0; i < 18; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("0")
                        .isValid(true)
                        .build());
            }

            // Use 'X' for strikes
            throws_.add(PlayerThrows.builder().throwId(19).player(player).fallenPines("X").isValid(false).build());
            throws_.add(PlayerThrows.builder().throwId(20).player(player).fallenPines("X").isValid(false).build());
            throws_.add(PlayerThrows.builder().throwId(21).player(player).fallenPines("X").isValid(false).build());

            players.put("player", throws_);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            Frame tenthFrame = result.get("player").get(9);
            // BUG: allMatch checks if all equals "10", but X doesn't equal "10"
            assertFalse(tenthFrame.isStrike());
        }

        @Test
        @DisplayName("Boundary: Single player mapping")
        void testSinglePlayerMapping() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();
            List<PlayerThrows> throws_ = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Solo")
                    .dateTime(LocalDateTime.now())
                    .build();

            for (int i = 0; i < 12; i++) {
                throws_.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player)
                        .fallenPines("10")
                        .isValid(true)
                        .build());
            }

            players.put("Solo", throws_);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(1, result.size());
            assertTrue(result.containsKey("Solo"));
        }

        @Test
        @DisplayName("Boundary: Multiple players with different games")
        void testMultiplePlayersMapping() throws IOException, NumberFormatException {
            Map<String, List<PlayerThrows>> players = new HashMap<>();

            // Player 1: Perfect game (12 strikes)
            List<PlayerThrows> player1Throws = new ArrayList<>();
            PlayerInfo player1 = PlayerInfo.builder()
                    .playerName("Perfect")
                    .dateTime(LocalDateTime.now())
                    .build();

            for (int i = 0; i < 12; i++) {
                player1Throws.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player1)
                        .fallenPines("10")
                        .isValid(true)
                        .build());
            }

            // Player 2: Gutter game (20 zeros)
            List<PlayerThrows> player2Throws = new ArrayList<>();
            PlayerInfo player2 = PlayerInfo.builder()
                    .playerName("Gutter")
                    .dateTime(LocalDateTime.now())
                    .build();

            for (int i = 0; i < 20; i++) {
                player2Throws.add(PlayerThrows.builder()
                        .throwId(i + 1)
                        .player(player2)
                        .fallenPines("0")
                        .isValid(true)
                        .build());
            }

            players.put("Perfect", player1Throws);
            players.put("Gutter", player2Throws);

            Map<String, List<Frame>> result = frameMapper.gameMapperToFrames(players);

            assertEquals(2, result.size());
            assertEquals(10, result.get("Perfect").size());
            assertEquals(10, result.get("Gutter").size());
        }
    }
}

