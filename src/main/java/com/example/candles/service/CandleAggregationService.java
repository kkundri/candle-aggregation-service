package com.example.candles.service;

import com.example.candles.model.BidAskEvent;
import com.example.candles.model.Candle;
import com.example.candles.model.Interval;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Core service that aggregates bid/ask events into OHLC candlesticks.
 * Thread-safe for concurrent event processing and history queries.
 */
@Service
public class CandleAggregationService {

    private static final Logger log = LoggerFactory.getLogger(CandleAggregationService.class);

    private final Map<String, Map<Interval, ConcurrentNavigableMap<Long, Candle>>> store = new ConcurrentHashMap<>();
    private final AtomicLong totalEventsProcessed = new AtomicLong(0);
    private final AtomicLong totalCandlesCreated = new AtomicLong(0);

    /**
     * Processes a bid/ask event and updates candles for all intervals.
     */
    public void onBidAsk(BidAskEvent event) {
        long tsSeconds = event.timestamp() / 1000L;
        double price = midPrice(event);

        log.debug("[EVENT] {} | Price: {} | Bid: {} | Ask: {}",
                event.symbol(),
                String.format("%.4f", price),
                String.format("%.4f", event.bid()),
                String.format("%.4f", event.ask()));

        for (Interval interval : Interval.values()) {
            long bucketStart = (tsSeconds / interval.getSeconds()) * interval.getSeconds();
            updateCandle(event.symbol(), interval, bucketStart, price);
        }

        long count = totalEventsProcessed.incrementAndGet();
        if (count % 1000 == 0) {
            log.info("[STATS] Processed {} events, created {} candles", count, totalCandlesCreated.get());
        }
    }

    /**
     * Retrieves historical candles for a symbol and interval within time range.
     */
    public List<Candle> getHistory(String symbol, Interval interval, long from, long to) {
        if (from > to) {
            return Collections.emptyList();
        }

        Map<Interval, ConcurrentNavigableMap<Long, Candle>> byInterval = store.get(symbol);
        if (byInterval == null) {
            return Collections.emptyList();
        }

        ConcurrentNavigableMap<Long, Candle> series = byInterval.get(interval);
        if (series == null || series.isEmpty()) {
            return Collections.emptyList();
        }

        long fromBucket = (from / interval.getSeconds()) * interval.getSeconds();
        long toBucket = (to / interval.getSeconds()) * interval.getSeconds();

        if (fromBucket > toBucket) {
            return Collections.emptyList();
        }

        return new ArrayList<>(series.subMap(fromBucket, true, toBucket, true).values());
    }

    private void updateCandle(String symbol, Interval interval, long bucketStart, double price) {
        Map<Interval, ConcurrentNavigableMap<Long, Candle>> byInterval =
                store.computeIfAbsent(symbol, s -> new ConcurrentHashMap<>());

        ConcurrentNavigableMap<Long, Candle> series =
                byInterval.computeIfAbsent(interval, i -> new ConcurrentSkipListMap<>());

        series.compute(bucketStart, (k, existing) -> {
            if (existing == null) {
                totalCandlesCreated.incrementAndGet();
                log.debug("[CANDLE NEW] {} | {} | Time: {} | Price: {}",
                        symbol, interval.getCode(), bucketStart, String.format("%.4f", price));
                return new Candle(bucketStart, price, price, price, price, 1L);
            }

            return new Candle(
                    bucketStart,
                    existing.open(),
                    Math.max(existing.high(), price),
                    Math.min(existing.low(), price),
                    price,
                    existing.volume() + 1
            );
        });
    }

    public List<String> getAvailableSymbols() {
        return store.keySet().stream().sorted().toList();
    }

    private static double midPrice(BidAskEvent event) {
        return (event.bid() + event.ask()) / 2.0;
    }

    public long getTotalEventsProcessed() {
        return totalEventsProcessed.get();
    }

    public long getTotalCandlesCreated() {
        return totalCandlesCreated.get();
    }

    public Map<String, Object> getStats() {
        return Map.of(
                "totalEventsProcessed", totalEventsProcessed.get(),
                "totalCandlesCreated", totalCandlesCreated.get(),
                "symbolCount", store.size(),
                "symbols", getAvailableSymbols()
        );
    }
}
