package com.example.candles.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Candle Record Tests")
class CandleTest {

    @Test
    @DisplayName("Should create Candle with all fields")
    void shouldCreateCandle() {
        Candle candle = new Candle(1620000000L, 100.0, 110.0, 90.0, 105.0, 50L);

        assertThat(candle.time()).isEqualTo(1620000000L);
        assertThat(candle.open()).isEqualTo(100.0);
        assertThat(candle.high()).isEqualTo(110.0);
        assertThat(candle.low()).isEqualTo(90.0);
        assertThat(candle.close()).isEqualTo(105.0);
        assertThat(candle.volume()).isEqualTo(50L);
    }

    @Test
    @DisplayName("Should support equality")
    void shouldSupportEquality() {
        Candle c1 = new Candle(1620000000L, 100.0, 110.0, 90.0, 105.0, 50L);
        Candle c2 = new Candle(1620000000L, 100.0, 110.0, 90.0, 105.0, 50L);

        assertThat(c1).isEqualTo(c2);
        assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
    }
}
