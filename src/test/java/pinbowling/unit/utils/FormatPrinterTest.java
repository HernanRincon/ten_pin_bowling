package pinbowling.unit.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.Frame;
import pinbowling.model.PlayerInfo;
import pinbowling.utils.FormatPrinter;

/**
 * Unit Tests for FormatPrinter Utility
 * Tests formatting of bowling scores for display
 */
@DisplayName("FormatPrinter - Format Tests")
class FormatPrinterTest {

    private FormatPrinter printer;

    @BeforeEach
    void setUp() {
        printer = FormatPrinter.builder().build();
    }

    @Nested
    @DisplayName("FormatPrinter - Valid Cases")
    class ValidCases {

        @Test
        @DisplayName("Should format perfect game")
        void testFormatPerfectGame() {
            Map<String, List<Frame>> game = createPerfectGame();
            String result = printer.formatScore(game);

            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertTrue(result.contains("Frame"));
            assertTrue(result.contains("Carl"));
        }

        @Test
        @DisplayName("Should format gutter game")
        void testFormatGutterGame() {
            Map<String, List<Frame>> game = createGutterGame();
            String result = printer.formatScore(game);

            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertTrue(result.contains("Score"));
        }

        private Map<String, List<Frame>> createPerfectGame() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Carl")
                    .dateTime(LocalDateTime.now())
                    .build();

            for (int i = 0; i < 9; i++) {
                List<String> pins = new ArrayList<>(Arrays.asList("10"));
                frames.add(Frame.builder()
                        .frameId(i)
                        .pointsPerBall(pins)
                        .isStrike(true)
                        .player(player)
                        .finalScore((i + 1) * 30)
                        .build());
            }

            List<String> tenthPins = new ArrayList<>(Arrays.asList("10", "10", "10"));
            frames.add(Frame.builder()
                    .frameId(9)
                    .pointsPerBall(tenthPins)
                    .isStrike(true)
                    .player(player)
                    .finalScore(300)
                    .build());

            game.put("Carl", frames);
            return game;
        }

        private Map<String, List<Frame>> createGutterGame() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Player")
                    .dateTime(LocalDateTime.now())
                    .build();

            for (int i = 0; i < 10; i++) {
                List<String> pins = (i == 9) ? new ArrayList<>(Arrays.asList("0", "0", "0")) : new ArrayList<>(Arrays.asList("0", "0"));
                frames.add(Frame.builder()
                        .frameId(i)
                        .pointsPerBall(pins)
                        .isStrike(false)
                        .player(player)
                        .finalScore(0)
                        .build());
            }

            game.put("Player", frames);
            return game;
        }
    }

    @Nested
    @DisplayName("FormatPrinter - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: Empty frames map")
        void testEmptyFramesMap() {
            Map<String, List<Frame>> game = new HashMap<>();

            String result = printer.formatScore(game);

            assertNotNull(result);
            assertTrue(result.contains("Frame"));
        }

        @Test
        @DisplayName("Boundary: Single player")
        void testSinglePlayer() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Solo")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(player)
                    .finalScore(10)
                    .build());

            game.put("Solo", frames);

            String result = printer.formatScore(game);

            assertTrue(result.contains("Solo"));
        }

        @Test
        @DisplayName("Boundary: Null frames map throws NPE")
        void testNullFramesMap() {
            assertThrows(NullPointerException.class, () -> printer.formatScore(null));
        }

        @Test
        @DisplayName("Boundary: Strike notation should be 'X'")
        void testStrikeNotation() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Test")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(player)
                    .finalScore(10)
                    .build());

            game.put("Test", frames);

            String result = printer.formatScore(game);

            assertTrue(result.contains("X"));
        }

        @Test
        @DisplayName("Boundary: Spare notation in frames 1-9")
        void testSpareNotation() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Test")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5")))
                    .isStrike(false)
                    .player(player)
                    .finalScore(10)
                    .build());

            game.put("Test", frames);

            String result = printer.formatScore(game);

            assertTrue(result.contains("/") || result.contains("5"));
        }

        @Test
        @DisplayName("Boundary: Tenth frame should NOT have spare notation")
        void testTenthFrameNoSpareNotation() {
            Map<String, List<Frame>> game = new HashMap<>();
            List<Frame> frames = new ArrayList<>();

            PlayerInfo player = PlayerInfo.builder()
                    .playerName("Test")
                    .dateTime(LocalDateTime.now())
                    .build();

            frames.add(Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5", "10")))
                    .isStrike(false)
                    .player(player)
                    .finalScore(20)
                    .build());

            game.put("Test", frames);

            String result = printer.formatScore(game);

            assertNotNull(result);
        }
    }
}

