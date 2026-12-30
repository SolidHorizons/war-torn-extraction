package net.solidhorizons.wartornextraction.logic;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ExtractionRulesTest {
    @Test void markedAreaIsExactlySevenBySeven() {
        int count = 0;
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            if (ExtractionRules.inside(x, 0, z)) count++;
        }
        assertEquals(49, count);
        assertTrue(ExtractionRules.inside(-3, 0, 3));
        assertFalse(ExtractionRules.inside(4, 0, -3));
    }

    @Test void noExtractionThroughTheFloorOrFromTheRoof() {
        assertFalse(ExtractionRules.inside(0, -1, 0));
        assertTrue(ExtractionRules.inside(0, 2, 0));
        assertFalse(ExtractionRules.inside(0, 3, 0));
        assertFalse(ExtractionRules.inside(Integer.MIN_VALUE, 0, 0));
    }

    @Test void countdownDoesNotDisplayZeroBeforeDeparture() {
        assertEquals(200, ExtractionRules.TICKS);
        assertEquals(10, ExtractionRules.secondsLeft(200));
        assertEquals(2, ExtractionRules.secondsLeft(21));
        assertEquals(1, ExtractionRules.secondsLeft(20));
        assertEquals(1, ExtractionRules.secondsLeft(1));
        assertEquals(0, ExtractionRules.secondsLeft(0));
    }
}
