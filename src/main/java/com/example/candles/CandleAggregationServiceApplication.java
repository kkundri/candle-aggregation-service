package com.example.candles;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Candle Aggregation Service - aggregates bid/ask events into OHLC candlesticks.
 */
@SpringBootApplication
@EnableScheduling
public class CandleAggregationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CandleAggregationServiceApplication.class, args);
    }
}
