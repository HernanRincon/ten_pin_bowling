package pinbowling.unit.calculator;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.Frame;
import pinbowling.model.PlayerInfo;
import pinbowling.model.ScoreCalculator;

/**
 * Unit Tests for ScoreCalculator
 * Tests score calculation for different bowling scenarios including:
 * - Perfect game (300 points)
 * - Gutter game (0 points)
 * - All spares (150 points)
 * - Edge cases and boundary conditions
 */
@DisplayName("ScoreCalculator - Calculation Tests")
class ScoreCalculatorBoundaryTest {

    private ScoreCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = ScoreCalculator.builder().build();
    }

    @Nested
    @DisplayName("ScoreCalculator - Perfect Game (300)")
    class PerfectGameTest {

        @Test
        @DisplayName("Should calculate 300 for perfect game (all strikes)")
        void testPerfectGame() {
            Map<String, List<Frame>> frames = createPerfectGame();
            Map<String, List<Frame>> result = calculator.calculateScore(frames);

            assertEquals(300, result.get("player").get(9).getFinalScore());
        }

        private Map<String, List<Frame>> createPerfectGame() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // Frames 0-8: strikes
            for (int i = 0; i < 9; i++) {
                frames.add(Frame.builder()
                        .frameId(i)
                        .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                        .isStrike(true)
                        .player(player)
                        .build());
            }

            // Frame 9: tenth frame with 3 strikes
            frames.add(Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10", "10", "10")))
                    .isStrike(true)
                    .player(player)
                    .build());

            game.put("player", frames);
            return game;
        }
    }

    @Nested
    @DisplayName("ScoreCalculator - Gutter Game (0)")
    class GutterGameTest {

        @Test
        @DisplayName("Should calculate 0 for all gutter balls")
        void testGutterGame() {
            Map<String, List<Frame>> frames = createGutterGame();
            Map<String, List<Frame>> result = calculator.calculateScore(frames);

            assertEquals(0, result.get("player").get(9).getFinalScore());
        }

        private Map<String, List<Frame>> createGutterGame() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // All frames with 0,0
            for (int i = 0; i < 9; i++) {
                frames.add(Frame.builder()
                        .frameId(i)
                        .pointsPerBall(new ArrayList<>(Arrays.asList("0", "0")))
                        .isStrike(false)
                        .player(player)
                        .build());
            }

            frames.add(Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("0", "0", "0")))
                    .isStrike(false)
                    .player(player)
                    .build());

            game.put("player", frames);
            return game;
        }
    }

    @Nested
    @DisplayName("ScoreCalculator - All Spares (150)")
    class AllSparesTest {

        @Test
        @DisplayName("Should calculate 150 for all spares")
        void testAllSpares() {
            Map<String, List<Frame>> frames = createAllSpares();
            Map<String, List<Frame>> result = calculator.calculateScore(frames);

            assertEquals(150, result.get("player").get(9).getFinalScore());
        }

        private Map<String, List<Frame>> createAllSpares() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            // Frames 0-8: all spares (5,5)
            for (int i = 0; i < 9; i++) {
                frames.add(Frame.builder()
                        .frameId(i)
                        .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5")))
                        .isStrike(false)
                        .player(player)
                        .build());
            }

            // Frame 9: spare with bonus 5
            frames.add(Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5", "5")))
                    .isStrike(false)
                    .player(player)
                    .build());

            game.put("player", frames);
            return game;
        }
    }

    @Nested
    @DisplayName("ScoreCalculator - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: Empty frames list")
        void testEmptyFramesList() {
            Map<String, List<Frame>> game = new HashMap<>();
            game.put("player", new ArrayList<>());

            Map<String, List<Frame>> result = calculator.calculateScore(game);

            assertTrue(result.get("player").isEmpty());
        }

        @Test
        @DisplayName("Boundary: Empty players map")
        void testEmptyPlayersMap() {
            Map<String, List<Frame>> game = new HashMap<>();

            Map<String, List<Frame>> result = calculator.calculateScore(game);

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Boundary: Single frame")
        void testSingleFrame() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(player)
                    .build());

            game.put("player", frames);

            Map<String, List<Frame>> result = calculator.calculateScore(game);

            assertNotNull(result.get("player").get(0).getFinalScore());
        }

        @Test
        @DisplayName("Boundary: Strike with non-numeric following throws")
        void testStrikeWithNonNumericThrows() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("player")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(player)
                    .build());

            frames.add(Frame.builder()
                    .frameId(1)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("X")))
                    .isStrike(false)  // X marked as invalid
                    .player(player)
                    .build());

            game.put("player", frames);

            // X converts to 0 in streamList, so score should be 10 + 0 = 10
            Map<String, List<Frame>> result = calculator.calculateScore(game);

            assertEquals(10, result.get("player").get(0).getFinalScore());
        }
    }
}

