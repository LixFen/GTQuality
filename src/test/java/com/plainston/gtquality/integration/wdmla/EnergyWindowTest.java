package com.plainston.gtquality.integration.wdmla;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnergyWindowTest {

    @Test
    void averagesTwentyCompletedTicksWithoutCountingPartialCurrentTick() {
        EnergyWindow window = new EnergyWindow();
        for (int tick = 0; tick < 20; tick++) window.record(tick, 16384, 8192);
        assertEquals(16384, window.generated(20));
        assertEquals(8192, window.output(20));
        window.record(20, 1000000, 1000000);
        assertEquals(16384, window.generated(20));
        assertEquals(8192, window.output(20));
        assertEquals((19 * 16384 + 1000000) / 20.0, window.generated(21));
    }

    @Test
    void countsStartupAndIdleTicksAsZeroAndExpiresAfterStopping() {
        EnergyWindow window = new EnergyWindow();
        assertEquals(0, window.output(100));
        window.record(100, 2000, 1000);
        assertEquals(0, window.output(100));
        assertEquals(50, window.output(101));
        assertEquals(50, window.output(120));
        assertEquals(0, window.output(121));
        assertEquals(0, window.generated(1000));
    }

    @Test
    void sumsMultipleEmissionsAndKeepsBufferedGenerationSeparateFromOutput() {
        EnergyWindow window = new EnergyWindow();
        window.record(10, 10000, 0);
        window.record(10, 0, 1000);
        window.record(10, 0, 2000);
        window.record(11, 0, 1000);
        assertEquals(500, window.generated(12));
        assertEquals(200, window.output(12));
        assertEquals(EnergyWindow.Lines.BOTH, EnergyWindow.lines(window.generated(12), window.output(12)));
    }

    @Test
    void averagesAmperesIndependentlyOfVoltageAndPacketDirection() {
        EnergyWindow window = new EnergyWindow();
        for (int tick = 0; tick < 10; tick++) window.record(tick, 0, 2);
        for (int tick = 10; tick < 20; tick++) window.record(tick, 0, 3);
        assertEquals(2.5, window.output(20));
        assertEquals(64, EnergyWindow.energy(-32, 2));
        assertEquals(0, EnergyWindow.energy(32, 0));
        assertEquals(0, EnergyWindow.energy(32, -1));
    }

    @Test
    void ringReuseAndTimeReversalDoNotResurrectOldSamples() {
        EnergyWindow window = new EnergyWindow();
        window.record(0, 100, 100);
        window.record(21, 200, 200);
        assertEquals(10, window.output(22));
        window.record(0, 300, 300);
        assertEquals(15, window.output(1));
        assertEquals(0, window.output(22));
    }

    @Test
    void energyProductsAndWindowSumsDoNotOverflowLong() {
        double amount = EnergyWindow.energy(Long.MIN_VALUE, 16);
        EnergyWindow window = new EnergyWindow();
        for (int tick = 0; tick < 20; tick++) window.record(tick, amount, amount);
        assertEquals(amount, window.generated(20));
    }

    @Test
    void mergesIdenticalValuesAndHidesOnlyZeroRows() {
        assertEquals(EnergyWindow.Lines.NONE, EnergyWindow.lines(0, 0));
        assertEquals(EnergyWindow.Lines.MERGED, EnergyWindow.lines(16384, 16384));
        assertEquals(EnergyWindow.Lines.GENERATED, EnergyWindow.lines(16384, 0));
        assertEquals(EnergyWindow.Lines.OUTPUT, EnergyWindow.lines(0, 8192));
        assertEquals(EnergyWindow.Lines.BOTH, EnergyWindow.lines(16384, 8192));
    }
}
