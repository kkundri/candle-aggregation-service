package com.example.candles.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Interval Enum Tests")
class IntervalTest {

    @ParameterizedTest
    @CsvSource({"1s,1", "5s,5", "1m,60", "15m,900", "1h,3600"})
    @DisplayName("Should return correct seconds for each interval")
    void shouldReturnCorrectSeconds(String code, long expectedSeconds) {
        Interval interval = Interval.fromCode(code);
        assertThat(interval.getSeconds()).isEqualTo(expectedSeconds);
        assertThat(interval.getCode()).isEqualTo(code);
    }

    @ParameterizedTest
    @CsvSource({"1S,1s", "1M,1m", "1H,1h", " 1m ,1m"})
    @DisplayName("Should handle case-insensitive and trimmed input")
    void shouldHandleCaseInsensitive(String input, String expectedCode) {
        assertThat(Interval.fromCode(input).getCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2s", "2m", "2h", "1d", "invalid", ""})
    @DisplayName("Should throw for invalid codes")
    void shouldThrowForInvalidCodes(String code) {
        assertThatThrownBy(() -> Interval.fromCode(code))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported interval");
    }

    @Test
    @DisplayName("Should throw for null")
    void shouldThrowForNull() {
        assertThatThrownBy(() -> Interval.fromCode(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null");
    }

    @Test
    @DisplayName("Should have 5 values")
    void shouldHaveFiveValues() {
        assertThat(Interval.values()).hasSize(5);
    }
}
