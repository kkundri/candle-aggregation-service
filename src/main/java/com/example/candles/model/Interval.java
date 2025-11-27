package com.example.candles.model;

import java.util.Locale;

/**
 * Supported candle time intervals: 1s, 5s, 1m, 15m, 1h.
 */
public enum Interval {

    ONE_SEC("1s", 1),
    FIVE_SEC("5s", 5),
    ONE_MIN("1m", 60),
    FIFTEEN_MIN("15m", 15 * 60),
    ONE_HOUR("1h", 60 * 60);

    private final String code;
    private final long seconds;

    Interval(String code, long seconds) {
        this.code = code;
        this.seconds = seconds;
    }

    public String getCode() {
        return code;
    }

    public long getSeconds() {
        return seconds;
    }

    /**
     * Parses interval code (case-insensitive, trims whitespace).
     */
    public static Interval fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Interval code must not be null");
        }

        String normalized = code.trim().toLowerCase(Locale.ROOT);

        for (Interval interval : values()) {
            if (interval.code.equals(normalized)) {
                return interval;
            }
        }

        throw new IllegalArgumentException("Unsupported interval: " + code +
                ". Valid values are: 1s, 5s, 1m, 15m, 1h");
    }
}
