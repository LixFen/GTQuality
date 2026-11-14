package com.plainston.gtquality.integration.wdmla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RecipeTimingTest {

    @Test
    void formatsProgressUsingOneCompactUnitForBothTimes() {
        assertEquals("4.40s/10.00s", RecipeTiming.times(2816, 6400, 32));
        assertEquals("4.00t/10.00t", RecipeTiming.times(128, 320, 32));
        assertEquals("0.50m/2.00m", RecipeTiming.times(19200, 76800, 32));
        assertEquals("0.00s/1.00s", RecipeTiming.times(-1, 640, 32));
        assertEquals("1.00s/1.00s", RecipeTiming.times(1000, 640, 32));
        assertEquals("--/--", RecipeTiming.times(100, 640, 0));
        assertEquals("0.00t/1.00t", RecipeTiming.times(0, 32, 64));
    }

    @Test
    void progressTimesKeepDecimalPlacesAcrossWholeNumbers() {
        assertEquals("0.95s/10.00s", RecipeTiming.times(608, 6400, 32));
        assertEquals("1.00s/10.00s", RecipeTiming.times(640, 6400, 32));
        assertEquals("1.05s/10.00s", RecipeTiming.times(672, 6400, 32));
    }

    @Test
    void effectiveRateIncludesActualPowerOverclockEfficiencyAndBatchSize() {
        RecipeTiming timing = new RecipeTiming();
        timing.start(1, 200);
        assertEquals(1, timing.rate(32, 6400));
        assertEquals(2, timing.rate(64, 6400));
        // Higher-tier overclock doubles the work, and 50% efficiency doubles it again.
        assertEquals(2, timing.rate(128, 12800));
        assertEquals(1, timing.rate(128, 25600));
        timing.start(16, 200);
        assertEquals(8, timing.rate(512, 204800));
        assertEquals(0, timing.rate(0, 204800));
        assertEquals(0, timing.rate(512, 0));
        // GT6 can finish at most one batch per tick, even with surplus progress energy.
        assertEquals(3200, timing.rate(512, 32));
    }

    @Test
    void maximumRateUsesSameRecipeAndBatchAtMachineInputLimit() {
        RecipeTiming timing = new RecipeTiming();
        timing.start(1, 200);
        assertEquals(4, timing.rate(256, 12800));
        assertEquals(16, timing.rate(1024, 12800));
        assertEquals(0, timing.rate(0, 12800));
        // Saturation at one batch per tick also applies to the maximum rate.
        assertEquals(200, timing.rate(32768, 12800));
        timing.start(16, 200);
        assertEquals(16, timing.rate(1024, 204800));
    }

    @Test
    void insufficientInputRemainsVisibleWithoutReportingRecipeProgress() {
        RecipeTiming timing = new RecipeTiming();
        assertEquals(0, timing.getInputPower(100));
        timing.recordInput(8, 100);
        assertEquals(8, timing.getInputPower(100));
        assertEquals(8, timing.getInputPower(101));
        assertEquals(0, timing.getPower(100, false));
        assertEquals(0, timing.getInputPower(102));
        timing.recordInput(0, 101);
        assertEquals(0, timing.getInputPower(101));
    }

    @Test
    void powerExpiresWhenMachineStopsAdvancing() {
        RecipeTiming timing = new RecipeTiming();
        assertEquals(0, timing.getPower(0, true));
        timing.advance(6400, 64, 100);
        assertEquals(64, timing.getPower(100, true));
        assertEquals(64, timing.getPower(101, true));
        assertEquals(0, timing.getPower(102, true));
        assertEquals(0, timing.getPower(100, false));
        assertEquals(0, timing.getPower(99, true));
        timing.advance(6400, 48, 101);
        assertEquals(48, timing.getPower(101, true));
        assertEquals(6400, timing.getWork());
    }

    @Test
    void rateColorsBlendFromRedThroughThemeColorToGreenAndClamp() {
        int normal = 0xCCCCCC;
        assertEquals(0xFF5555, RecipeTiming.rateColor(0, normal));
        assertEquals(0xFF5555, RecipeTiming.rateColor(-1, normal));
        assertEquals(normal, RecipeTiming.rateColor(1, normal));
        assertEquals(0x55FF55, RecipeTiming.rateColor(16, normal));
        assertEquals(RecipeTiming.rateColor(16, normal), RecipeTiming.rateColor(64, normal));
        int slow = RecipeTiming.rateColor(0.5, normal);
        int fast = RecipeTiming.rateColor(8, normal);
        assertTrue(((slow >> 16) & 255) > ((normal >> 16) & 255));
        assertTrue(((slow >> 8) & 255) < ((normal >> 8) & 255));
        assertTrue(((fast >> 16) & 255) < ((normal >> 16) & 255));
        assertTrue(((fast >> 8) & 255) > ((normal >> 8) & 255));
    }

    @Test
    void numbersKeepFractionalRatesWithoutTrailingZeros() {
        assertEquals("0", RecipeTiming.number(0));
        assertEquals("1", RecipeTiming.number(1));
        assertEquals("2.5", RecipeTiming.number(2.5));
        assertEquals("0.25", RecipeTiming.number(0.25));
        assertEquals("16", RecipeTiming.number(16));
    }
}
