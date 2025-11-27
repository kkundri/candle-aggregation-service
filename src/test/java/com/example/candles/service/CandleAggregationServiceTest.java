package com.example.candles.service;

import com.example.candles.model.BidAskEvent;
import com.example.candles.model.Candle;
import com.example.candles.model.Interval;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CandleAggregationService Tests")
class CandleAggregationServiceTest {

    private CandleAggregationService service;

    @BeforeEach
    void setUp() {
        service = new CandleAggregationService();
    }

    @Test
    @DisplayName("Should create candle with correct OHLCV for first event")
    void shouldCreateCandleForFirstEvent() {
        long timestampMs = 1620000000000L;
        service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0, 30002.0, timestampMs));

        List<Candle> candles = service.getHistory("BTC-USD", Interval.ONE_MIN, 1620000000L, 1620000060L);

        assertThat(candles).hasSize(1);
        Candle candle = candles.get(0);
        assertThat(candle.open()).isEqualTo(30001.0);
        assertThat(candle.high()).isEqualTo(30001.0);
        assertThat(candle.low()).isEqualTo(30001.0);
        assertThat(candle.close()).isEqualTo(30001.0);
        assertThat(candle.volume()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should update OHLC correctly on subsequent ticks")
    void shouldUpdateOhlcCorrectly() {
        long ts = 1620000000000L;
        service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0, 30002.0, ts));
        service.onBidAsk(new BidAskEvent("BTC-USD", 30100.0, 30102.0, ts + 1000));
        service.onBidAsk(new BidAskEvent("BTC-USD", 29900.0, 29902.0, ts + 2000));
        service.onBidAsk(new BidAskEvent("BTC-USD", 30050.0, 30052.0, ts + 3000));

        List<Candle> candles = service.getHistory("BTC-USD", Interval.ONE_MIN, 1620000000L, 1620000060L);

        assertThat(candles).hasSize(1);
        Candle candle = candles.get(0);
        assertThat(candle.open()).isEqualTo(30001.0);
        assertThat(candle.high()).isEqualTo(30101.0);
        assertThat(candle.low()).isEqualTo(29901.0);
        assertThat(candle.close()).isEqualTo(30051.0);
        assertThat(candle.volume()).isEqualTo(4L);
    }

    @Test
    @DisplayName("Should handle multiple symbols independently")
    void shouldHandleMultipleSymbols() {
        long ts = 1620000000000L;
        service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0, 30002.0, ts));
        service.onBidAsk(new BidAskEvent("ETH-USD", 2000.0, 2002.0, ts));

        List<Candle> btc = service.getHistory("BTC-USD", Interval.ONE_MIN, 1620000000L, 1620000060L);
        List<Candle> eth = service.getHistory("ETH-USD", Interval.ONE_MIN, 1620000000L, 1620000060L);

        assertThat(btc).hasSize(1);
        assertThat(btc.get(0).open()).isEqualTo(30001.0);
        assertThat(eth).hasSize(1);
        assertThat(eth.get(0).open()).isEqualTo(2001.0);
    }

    @Test
    @DisplayName("Should create candles for all intervals")
    void shouldCreateCandlesForAllIntervals() {
        service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0, 30002.0, 1620000000000L));

        for (Interval interval : Interval.values()) {
            long bucket = (1620000000L / interval.getSeconds()) * interval.getSeconds();
            List<Candle> candles = service.getHistory("BTC-USD", interval, bucket, bucket + interval.getSeconds());
            assertThat(candles).as("Interval %s", interval.getCode()).hasSize(1);
        }
    }

    @Test
    @DisplayName("Should return empty list for unknown symbol")
    void shouldReturnEmptyForUnknownSymbol() {
        service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0, 30002.0, 1620000000000L));

        List<Candle> candles = service.getHistory("UNKNOWN", Interval.ONE_MIN, 1620000000L, 1620000060L);

        assertThat(candles).isEmpty();
    }

    @Test
    @DisplayName("Should handle concurrent events safely")
    void shouldHandleConcurrentEvents() throws InterruptedException {
        int threads = 5, eventsPerThread = 100;
        long ts = 1620000000000L;

        Thread[] workers = new Thread[threads];
        for (int t = 0; t < threads; t++) {
            final int id = t;
            workers[t] = new Thread(() -> {
                for (int i = 0; i < eventsPerThread; i++) {
                    service.onBidAsk(new BidAskEvent("BTC-USD", 30000.0 + id, 30002.0 + id, ts + i));
                }
            });
        }

        for (Thread w : workers) w.start();
        for (Thread w : workers) w.join();

        List<Candle> candles = service.getHistory("BTC-USD", Interval.ONE_MIN, 1620000000L, 1620000060L);
        assertThat(candles).hasSize(1);
        assertThat(candles.get(0).volume()).isEqualTo(threads * eventsPerThread);
    }
}
