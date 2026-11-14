package com.plainston.gtquality.integration.wdmla;

import java.util.Arrays;

/** A fixed second of completed game ticks; missing ticks count as zero. */
public final class EnergyWindow {

    public interface Access {

        EnergyWindow gtquality$getEnergyWindow();
    }

    public enum Lines {
        NONE,
        MERGED,
        GENERATED,
        OUTPUT,
        BOTH
    }

    private static final int TICKS = 20;
    // Keep the current, incomplete tick as well as the preceding twenty ticks.
    private final long[] ticks = new long[TICKS + 1];
    private final double[] generated = new double[TICKS + 1];
    private final double[] output = new double[TICKS + 1];
    private long lastTick = Long.MIN_VALUE;

    public EnergyWindow() {
        Arrays.fill(ticks, Long.MIN_VALUE);
    }

    public void record(long tick, double produced, double transferred) {
        if (tick < lastTick) Arrays.fill(ticks, Long.MIN_VALUE);
        lastTick = tick;
        int slot = (int) Math.floorMod(tick, (long) ticks.length);
        if (ticks[slot] != tick) {
            ticks[slot] = tick;
            generated[slot] = 0;
            output[slot] = 0;
        }
        generated[slot] += produced;
        output[slot] += transferred;
    }

    public double generated(long now) {
        return average(now, generated);
    }

    public double output(long now) {
        return average(now, output);
    }

    private double average(long now, double[] values) {
        double sum = 0;
        for (int i = 0; i < ticks.length; i++) {
            if (ticks[i] != Long.MIN_VALUE && ticks[i] < now && now - ticks[i] <= TICKS) sum += values[i];
        }
        return sum / TICKS;
    }

    public static Lines lines(double produced, double transferred) {
        if (produced <= 0) return transferred > 0 ? Lines.OUTPUT : Lines.NONE;
        if (transferred <= 0) return Lines.GENERATED;
        return produced == transferred ? Lines.MERGED : Lines.BOTH;
    }

    public static double energy(long size, long packets) {
        return Math.abs((double) size) * Math.max(0, packets);
    }
}
