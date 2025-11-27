package com.example.candles.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BidAskEvent Record Tests")
class BidAskEventTest {

    @Test
    @DisplayName("Should create event with all fields")
    void shouldCreateEvent() {
        BidAskEvent event = new BidAskEvent("BTC-USD", 30000.50, 30001.25, 1620000000000L);

        assertThat(event.symbol()).isEqualTo("BTC-USD");
        assertThat(event.bid()).isEqualTo(30000.50);
        assertThat(event.ask()).isEqualTo(30001.25);
        assertThat(event.timestamp()).isEqualTo(1620000000000L);
    }

    @Test
    @DisplayName("Should support equality")
    void shouldSupportEquality() {
        BidAskEvent e1 = new BidAskEvent("ETH-USD", 2000.0, 2001.0, 1620000000000L);
        BidAskEvent e2 = new BidAskEvent("ETH-USD", 2000.0, 2001.0, 1620000000000L);

        assertThat(e1).isEqualTo(e2);
        assertThat(e1.hashCode()).isEqualTo(e2.hashCode());
    }
}
