package pinbowling.unit.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pinbowling.model.Frame;
import pinbowling.model.PlayerInfo;

/**
 * Unit Tests for Frame Model
 * Tests all boundary cases for frame data structure
 */
@DisplayName("Frame - Model Tests")
class FrameTest {

    private PlayerInfo playerInfo;

    @BeforeEach
    void setUp() {
        playerInfo = PlayerInfo.builder()
                .playerName("TestPlayer")
                .dateTime(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Frame - Valid Cases")
    class ValidCases {

        @Test
        @DisplayName("Should create Frame with single strike")
        void testCreateFrameStrike() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertEquals(0, frame.getFrameId());
            assertTrue(frame.isStrike());
            assertEquals(1, frame.getPointsPerBall().size());
        }

        @Test
        @DisplayName("Should create Frame with spare")
        void testCreateFrameSpare() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5")))
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(0, frame.getFrameId());
            assertFalse(frame.isStrike());
            assertEquals(2, frame.getPointsPerBall().size());
        }

        @Test
        @DisplayName("Should create Frame with regular throws")
        void testCreateFrameRegular() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("3", "4")))
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(0, frame.getFrameId());
            assertEquals(2, frame.getPointsPerBall().size());
        }

        @Test
        @DisplayName("Should create tenth frame with 3 throws")
        void testCreateTenthFrameWithThreeThrows() {
            Frame frame = Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10", "10", "10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .finalScore(300)
                    .build();

            assertEquals(9, frame.getFrameId());
            assertEquals(3, frame.getPointsPerBall().size());
            assertEquals(300, frame.getFinalScore());
        }
    }

    @Nested
    @DisplayName("Frame - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: frameId = 0 (first frame)")
        void testFirstFrameId() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertEquals(0, frame.getFrameId());
        }

        @Test
        @DisplayName("Boundary: frameId = 9 (tenth frame)")
        void testTenthFrameId() {
            Frame frame = Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10", "10", "10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertEquals(9, frame.getFrameId());
        }

        @Test
        @DisplayName("Boundary: frameId = -1 (negative)")
        void testNegativeFrameId() {
            Frame frame = Frame.builder()
                    .frameId(-1)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertEquals(-1, frame.getFrameId());
        }

        @Test
        @DisplayName("Boundary: frameId > 9 (too many frames)")
        void testFrameIdTooHigh() {
            Frame frame = Frame.builder()
                    .frameId(10)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertEquals(10, frame.getFrameId());
        }

        @Test
        @DisplayName("Boundary: pointsPerBall = null")
        void testNullPointsPerBall() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(null)
                    .isStrike(true)
                    .player(playerInfo)
                    .build();

            assertNull(frame.getPointsPerBall());
        }

        @Test
        @DisplayName("Boundary: pointsPerBall = empty list")
        void testEmptyPointsPerBall() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>())
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(0, frame.getPointsPerBall().size());
        }

        @Test
        @DisplayName("Boundary: pointsPerBall with single 0")
        void testSingleZeroThrow() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("0")))
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(1, frame.getPointsPerBall().size());
            assertEquals("0", frame.getPointsPerBall().get(0));
        }

        @Test
        @DisplayName("Boundary: pointsPerBall with gutter balls")
        void testGutterBalls() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("0", "0")))
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(2, frame.getPointsPerBall().size());
            assertTrue(frame.getPointsPerBall().stream().allMatch(p -> p.equals("0")));
        }

        @Test
        @DisplayName("Boundary: pointsPerBall with 3 elements in non-tenth frame (invalid)")
        void testThreeThrowsInNormalFrame() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5", "10")))
                    .isStrike(false)
                    .player(playerInfo)
                    .build();

            assertEquals(3, frame.getPointsPerBall().size());
        }

        @Test
        @DisplayName("Boundary: finalScore = 0")
        void testZeroFinalScore() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("0", "0")))
                    .isStrike(false)
                    .player(playerInfo)
                    .finalScore(0)
                    .build();

            assertEquals(0, frame.getFinalScore());
        }

        @Test
        @DisplayName("Boundary: finalScore = 300 (perfect game)")
        void testPerfectFinalScore() {
            Frame frame = Frame.builder()
                    .frameId(9)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10", "10", "10")))
                    .isStrike(true)
                    .player(playerInfo)
                    .finalScore(300)
                    .build();

            assertEquals(300, frame.getFinalScore());
        }

        @Test
        @DisplayName("Boundary: finalScore = null")
        void testNullFinalScore() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("5", "5")))
                    .isStrike(false)
                    .player(playerInfo)
                    .finalScore(null)
                    .build();

            assertNull(frame.getFinalScore());
        }

        @Test
        @DisplayName("Boundary: player = null")
        void testNullPlayer() {
            Frame frame = Frame.builder()
                    .frameId(0)
                    .pointsPerBall(new ArrayList<>(Arrays.asList("10")))
                    .isStrike(true)
                    .player(null)
                    .build();

            assertNull(frame.getPlayer());
        }
    }
}

