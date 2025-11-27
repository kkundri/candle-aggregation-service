package com.example.candles.stream;

import com.example.candles.model.BidAskEvent;

/**
 * Listener for receiving market data events from a MarketDataSource.
 */
@FunctionalInterface
public interface MarketDataListener {

    void onEvent(BidAskEvent event);
}
