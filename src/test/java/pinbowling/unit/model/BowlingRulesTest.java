package pinbowling.unit.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pinbowling.model.BowlingRules;

/**
 * Unit Tests for BowlingRules Enum
 * Tests all bowling rule definitions and descriptions
 */
@DisplayName("BowlingRules - Model Tests")
class BowlingRulesTest {

    @Test
    @DisplayName("Should have MAX_PINES rule of 10")
    void testMaxPines() {
        assertEquals("10", BowlingRules.MAX_PINES.getRule());
    }

    @Test
    @DisplayName("Should have STRIKE rule of 10")
    void testStrike() {
        assertEquals("10", BowlingRules.STRIKE.getRule());
    }

    @Test
    @DisplayName("Should have MAX_FRAME rule of 10")
    void testMaxFrame() {
        assertEquals("10", BowlingRules.MAX_FRAME.getRule());
    }

    @Test
    @DisplayName("Should have INVALID_PINES_VALUE description")
    void testInvalidPinesValueDescription() {
        assertNotNull(BowlingRules.INVALID_PINES_VALUE.getDescription());
        assertTrue(BowlingRules.INVALID_PINES_VALUE.getDescription().contains("valid"));
    }

    @Test
    @DisplayName("Should have FILE_ERROR description")
    void testFileErrorDescription() {
        assertNotNull(BowlingRules.FILE_ERROR.getDescription());
        assertTrue(BowlingRules.FILE_ERROR.getDescription().contains("path file"));
    }
}

