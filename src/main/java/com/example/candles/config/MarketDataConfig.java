package com.example.candles.config;

import com.example.candles.service.CandleAggregationService;
import com.example.candles.stream.MarketDataSource;
import com.example.candles.stream.WebSocketMarketDataSource;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration for market data stream ingestion.
 */
@Configuration
public class MarketDataConfig {

    private static final Logger log = LoggerFactory.getLogger(MarketDataConfig.class);

    @Value("${market-data.symbols:BTC-USD,ETH-USD}")
    private List<String> symbols;

    @Value("${market-data.websocket-url:wss://ws-feed.exchange.coinbase.com}")
    private String websocketUrl;

    private final CandleAggregationService aggregationService;
    private MarketDataSource marketDataSource;

    public MarketDataConfig(CandleAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @Bean
    public MarketDataSource marketDataSource() {
        log.info("Configuring WebSocket market data source: url={}, symbols={}", websocketUrl, symbols);
        marketDataSource = new WebSocketMarketDataSource(websocketUrl, symbols);
        marketDataSource.addListener(aggregationService::onBidAsk);
        marketDataSource.start();
        log.info("Market data source started successfully");
        return marketDataSource;
    }

    @PreDestroy
    public void stopDataSource() {
        if (marketDataSource != null) {
            log.info("Stopping market data source...");
            marketDataSource.stop();
        }
    }
}
