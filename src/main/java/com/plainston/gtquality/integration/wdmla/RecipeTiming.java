package com.plainston.gtquality.integration.wdmla;

import java.util.Locale;

/** Actual progress energy and batch metadata, independent of the optional HUD classes. */
public final class RecipeTiming {

    public interface Access {

        RecipeTiming gtquality$getRecipeTiming();
    }

    private int batchSize;
    private long duration;
    private long work;
    private long power;
    private long lastTick = Long.MIN_VALUE;
    private long inputPower;
    private long inputTick = Long.MIN_VALUE;

    public void start(int count, long recipeDuration) {
        batchSize = count;
        duration = recipeDuration;
    }

    public void advance(long totalWork, long inputPower, long tick) {
        work = totalWork;
        power = inputPower;
        lastTick = tick;
    }

    public void recordInput(long acceptedPower, long tick) {
        inputPower = acceptedPower;
        inputTick = tick;
    }

    public long getInputPower(long tick) {
        return inputTick != Long.MIN_VALUE && tick >= inputTick && tick - inputTick <= 1 ? inputPower : 0;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public long getDuration() {
        return duration;
    }

    public long getWork() {
        return work;
    }

    public long getPower(long tick, boolean running) {
        return running && lastTick != Long.MIN_VALUE && tick >= lastTick && tick - lastTick <= 1 ? power : 0;
    }

    public double rate(long inputPower, long totalWork) {
        return totalWork > 0 ? (double) Math.min(inputPower, totalWork) * duration * batchSize / totalWork : 0;
    }

    public static String times(long progress, long totalWork, long inputPower) {
        if (inputPower <= 0 || totalWork <= 0) return "--/--";
        inputPower = Math.min(inputPower, totalWork);
        double total = (double) totalWork / inputPower;
        double current = (double) Math.max(0, Math.min(progress, totalWork)) / inputPower;
        double unit = total < 20 ? 1 : total < 1200 ? 20 : 1200;
        String suffix = unit == 1 ? "t" : unit == 20 ? "s" : "m";
        return String.format(Locale.ROOT, "%.2f%s/%.2f%s", current / unit, suffix, total / unit, suffix);
    }

    public static String number(double value) {
        String text = String.format(Locale.ROOT, "%.2f", value);
        if (!text.endsWith("0")) return text;
        return text.substring(0, text.length() - (text.endsWith(".00") ? 3 : 1));
    }

    public static int rateColor(double rate, int normal) {
        int target = rate < 1 ? 0xFF5555 : 0x55FF55;
        double amount = rate < 1 ? 1 - Math.max(0, rate) : Math.min(1, (rate - 1) / 15);
        int color = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (normal >> shift) & 255;
            int to = (target >> shift) & 255;
            color |= (int) Math.round(from + (to - from) * amount) << shift;
        }
        return color;
    }
}
