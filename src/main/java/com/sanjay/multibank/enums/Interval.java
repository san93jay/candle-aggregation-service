package com.sanjay.multibank.enums;

import java.util.Arrays;
import java.util.Optional;

public enum Interval {
    S1 ("1s",  1_000L),
    S5 ("5s",  5_000L),
    M1 ("1m",  60_000L),
    M5 ("5m",  300_000L),
    M15("15m", 900_000L),
    H1 ("1h",  3_600_000L);

    private final String label;
    private final long durationMs;

    Interval(String label, long durationMs) {
        this.label = label;
        this.durationMs = durationMs;
    }

    public String getLabel() { return label; }
    public long getDurationMs() { return durationMs; }

    /**
     * Returns the candle open-time (Unix seconds) for the bucket containing.
     */
    public long bucketSeconds(long timestampMs) {
        return (timestampMs / durationMs) * (durationMs / 1000L);
    }

    public static Optional<Interval> fromLabel(String label) {
        return Arrays.stream(values())
                .filter(i -> i.label.equalsIgnoreCase(label))
                .findFirst();
    }
}

