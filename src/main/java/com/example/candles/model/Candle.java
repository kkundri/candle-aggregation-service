package com.example.candles.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * OHLC candlestick with synthetic volume (tick count).
 */
@Schema(description = "OHLC Candlestick with synthetic volume")
public record Candle(
        @Schema(description = "Candle start time in UNIX epoch seconds", example = "1700000000")
        long time,

        @Schema(description = "Opening price", example = "43500.0")
        double open,

        @Schema(description = "Highest price", example = "43550.0")
        double high,

        @Schema(description = "Lowest price", example = "43480.0")
        double low,

        @Schema(description = "Closing price", example = "43520.0")
        double close,

        @Schema(description = "Synthetic volume (tick count)", example = "42")
        long volume
) {
    public boolean isBullish() {
        return close > open;
    }

    public boolean isBearish() {
        return close < open;
    }

    public double range() {
        return high - low;
    }

    public double bodySize() {
        return Math.abs(close - open);
    }
}
