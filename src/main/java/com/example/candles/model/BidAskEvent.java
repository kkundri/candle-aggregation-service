package com.example.candles.model;

/**
 * Bid/ask market data tick. Timestamp is in milliseconds.
 */
public record BidAskEvent(String symbol, double bid, double ask, long timestamp) {

    public double midPrice() {
        return (bid + ask) / 2.0;
    }

    public double spread() {
        return ask - bid;
    }
}
