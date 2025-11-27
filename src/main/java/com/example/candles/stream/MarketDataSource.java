package com.example.candles.stream;

/**
 * Interface for market data sources that emit bid/ask events.
 */
public interface MarketDataSource {

    void start();

    void stop();

    void addListener(MarketDataListener listener);

    void removeListener(MarketDataListener listener);

    boolean isRunning();
}
