package pinbowling.unit.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pinbowling.model.PlayerInfo;
import pinbowling.model.PlayerThrows;
import pinbowling.utils.InfoMapper;

/**
 * Comprehensive Unit Tests for InfoMapper Utility
 * Tests all boundary cases for file parsing and data mapping
 */
@DisplayName("InfoMapper - File Parsing Tests")
class InfoMapperTest {

    private InfoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = InfoMapper.builder().build();
    }

    @Nested
    @DisplayName("InfoMapper - Valid Cases")
    class ValidCases {

        @Test
        @DisplayName("Should parse file with multiple players")
        void testParseMultiplePlayers(@TempDir java.nio.file.Path tempDir) throws IOException {
            // Create test file
            java.nio.file.Path testFile = tempDir.resolve("test.txt");
            Files.write(testFile, "Carl 10\nCarl 3\nJohn 5\nJohn 5".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(2, result.size());
            assertTrue(result.containsKey("Carl"));
            assertTrue(result.containsKey("John"));
            assertEquals(2, result.get("Carl").size());
            assertEquals(2, result.get("John").size());
        }

        @Test
        @DisplayName("Should parse numeric pin values")
        void testParseNumericPins(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("test.txt");
            Files.write(testFile, "Player1 5\nPlayer1 3".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(1, result.size());
            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("5", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Should parse non-numeric values (X, F)")
        void testParseNonNumericPins(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("test.txt");
            Files.write(testFile, "Player1 X\nPlayer1 F".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(1, result.size());
            assertFalse(result.get("Player1").get(0).isValid());
            assertEquals("X", result.get("Player1").get(0).getFallenPines());
            assertFalse(result.get("Player1").get(1).isValid());
            assertEquals("F", result.get("Player1").get(1).getFallenPines());
        }

        @Test
        @DisplayName("Should generate incrementing throw IDs")
        void testThrowIdIncrementing(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("test.txt");
            Files.write(testFile, "Player1 5\nPlayer1 3\nPlayer2 10".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(1, result.get("Player1").get(0).getThrowId());
            assertEquals(2, result.get("Player1").get(1).getThrowId());
        }
    }

    @Nested
    @DisplayName("InfoMapper - Boundary Cases")
    class BoundaryCases {

        @Test
        @DisplayName("Boundary: Empty file")
        void testEmptyFile(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("empty.txt");
            Files.write(testFile, "".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Boundary: File with blank lines causes IndexOutOfBoundsException")
        void testFileWithBlankLines(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("blank.txt");
            Files.write(testFile, "Player1 10\n\nPlayer2 5".getBytes());

            assertThrows(IndexOutOfBoundsException.class, () -> mapper.playersInfo(testFile.toString()));
        }

        @Test
        @DisplayName("Boundary: File with only one throw")
        void testSingleThrow(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("single.txt");
            Files.write(testFile, "Player1 10".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(1, result.size());
            assertEquals(1, result.get("Player1").size());
        }

        @Test
        @DisplayName("Boundary: Case sensitivity - 'John' vs 'john' create different groups (BUG)")
        void testCaseSensitivity(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("case.txt");
            Files.write(testFile, "John 10\njohn 5".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            // BUG: Should be 1 player, but due to case sensitivity creates 2
            assertEquals(2, result.size());
            assertTrue(result.containsKey("John"));
            assertTrue(result.containsKey("john"));
        }

        @Test
        @DisplayName("Boundary: File with extra spaces causes issues")
        void testExtraSpaces(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("spaces.txt");
            Files.write(testFile, "Player1  10".getBytes());  // Two spaces

            assertThrows(IndexOutOfBoundsException.class, () -> mapper.playersInfo(testFile.toString()));
        }

        @Test
        @DisplayName("Boundary: Line with only player name (missing pin value)")
        void testMissingPinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("missing.txt");
            Files.write(testFile, "Player1".getBytes());

            assertThrows(IndexOutOfBoundsException.class, () -> mapper.playersInfo(testFile.toString()));
        }

        @Test
        @DisplayName("Boundary: Player name with spaces breaks parsing")
        void testPlayerNameWithSpaces(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("spaces_name.txt");
            Files.write(testFile, "John Doe 10".getBytes());

            // split(" ") creates 3 tokens: ["John", "Doe", "10"]
            assertThrows(IndexOutOfBoundsException.class, () -> mapper.playersInfo(testFile.toString()));
        }

        @Test
        @DisplayName("Boundary: Invalid file path throws IOException")
        void testInvalidFilePath() {
            assertThrows(IOException.class, () -> mapper.playersInfo("nonexistent/path/file.txt"));
        }

        @Test
        @DisplayName("Boundary: Null file path")
        void testNullFilePath() {
            assertThrows(NullPointerException.class, () -> mapper.playersInfo(null));
        }

        @Test
        @DisplayName("Boundary: Zero pin value")
        void testZeroPinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("zero.txt");
            Files.write(testFile, "Player1 0".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("0", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Boundary: Maximum pin value (10)")
        void testMaxPinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("max.txt");
            Files.write(testFile, "Player1 10".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("10", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Boundary: Out of range pin value (11)")
        void testOutOfRangePinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("outofrange.txt");
            Files.write(testFile, "Player1 11".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("11", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Boundary: Negative pin value")
        void testNegativePinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("negative.txt");
            Files.write(testFile, "Player1 -5".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("-5", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Boundary: Decimal pin value")
        void testDecimalPinValue(@TempDir java.nio.file.Path tempDir) throws IOException {
            java.nio.file.Path testFile = tempDir.resolve("decimal.txt");
            Files.write(testFile, "Player1 3.5".getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertTrue(result.get("Player1").get(0).isValid());
            assertEquals("3.5", result.get("Player1").get(0).getFallenPines());
        }

        @Test
        @DisplayName("Boundary: Large number of players")
        void testManyPlayers(@TempDir java.nio.file.Path tempDir) throws IOException {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 100; i++) {
                sb.append("Player").append(i).append(" ").append(i % 11).append("\n");
            }
            java.nio.file.Path testFile = tempDir.resolve("many.txt");
            Files.write(testFile, sb.toString().getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertEquals(100, result.size());
        }

        @Test
        @DisplayName("Boundary: Very long line")
        void testVeryLongLine(@TempDir java.nio.file.Path tempDir) throws IOException {
            String longName = "P" + "a".repeat(10000) + " 10";
            java.nio.file.Path testFile = tempDir.resolve("long.txt");
            Files.write(testFile, longName.getBytes());

            Map<String, List<PlayerThrows>> result = mapper.playersInfo(testFile.toString());

            assertFalse(result.isEmpty());
        }
    }
}

