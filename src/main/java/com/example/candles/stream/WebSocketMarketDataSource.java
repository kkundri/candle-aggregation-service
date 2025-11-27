package com.example.candles.stream;

import com.example.candles.model.BidAskEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * WebSocket-based market data source (e.g., Coinbase).
 */
public class WebSocketMarketDataSource implements MarketDataSource {

    private static final Logger log = LoggerFactory.getLogger(WebSocketMarketDataSource.class);

    private final String wsUrl;
    private final List<String> symbols;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<MarketDataListener> listeners = new CopyOnWriteArrayList<>();

    private WebSocket webSocket;
    private volatile boolean running = false;
    private final StringBuilder messageBuffer = new StringBuilder();

    public WebSocketMarketDataSource(String wsUrl, List<String> symbols) {
        this.wsUrl = wsUrl;
        this.symbols = List.copyOf(symbols);
    }

    @Override
    public void start() {
        if (running) {
            log.warn("WebSocketMarketDataSource is already running");
            return;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            CountDownLatch connectLatch = new CountDownLatch(1);

            webSocket = client.newWebSocketBuilder()
                    .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {
                        @Override
                        public void onOpen(WebSocket ws) {
                            log.info("WebSocket connected to {}", wsUrl);
                            running = true;
                            connectLatch.countDown();
                            subscribe(ws);
                            ws.request(1);
                        }

                        @Override
                        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                            messageBuffer.append(data);
                            if (last) {
                                processMessage(messageBuffer.toString());
                                messageBuffer.setLength(0);
                            }
                            ws.request(1);
                            return null;
                        }

                        @Override
                        public CompletionStage<?> onBinary(WebSocket ws, ByteBuffer data, boolean last) {
                            ws.request(1);
                            return null;
                        }

                        @Override
                        public CompletionStage<?> onClose(WebSocket ws, int statusCode, String reason) {
                            log.info("WebSocket closed: {} - {}", statusCode, reason);
                            running = false;
                            return null;
                        }

                        @Override
                        public void onError(WebSocket ws, Throwable error) {
                            log.error("WebSocket error: {}", error.getMessage());
                            running = false;
                        }
                    })
                    .join();

            if (!connectLatch.await(10, TimeUnit.SECONDS)) {
                log.error("WebSocket connection timeout");
                stop();
            }

        } catch (Exception e) {
            log.error("Failed to connect WebSocket: {}", e.getMessage());
            running = false;
        }
    }

    @Override
    public void stop() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Closing");
        }
        running = false;
        log.info("WebSocketMarketDataSource stopped");
    }

    @Override
    public void addListener(MarketDataListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(MarketDataListener listener) {
        listeners.remove(listener);
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    protected void subscribe(WebSocket ws) {
        String subscribeMsg = String.format("""
                {"type":"subscribe","product_ids":%s,"channels":["ticker"]}
                """, objectMapper.valueToTree(symbols));
        ws.sendText(subscribeMsg, true);
        log.info("Subscribed to symbols: {}", symbols);
    }

    protected void processMessage(String message) {
        log.debug("[WebSocket RAW] {}", message);

        try {
            JsonNode json = objectMapper.readTree(message);
            String messageType = json.path("type").asText();

            if ("ticker".equals(messageType)) {
                String symbol = json.path("product_id").asText();
                double bid = json.path("best_bid").asDouble();
                double ask = json.path("best_ask").asDouble();
                long timestamp = System.currentTimeMillis();

                if (json.has("time")) {
                    try {
                        timestamp = java.time.Instant.parse(json.path("time").asText()).toEpochMilli();
                    } catch (Exception ignored) {
                    }
                }

                if (bid > 0 && ask > 0) {
                    double midPrice = (bid + ask) / 2.0;
                    log.info("[TICK] {} | Bid: {} | Ask: {} | Mid: {}",
                            symbol,
                            String.format("%.4f", bid),
                            String.format("%.4f", ask),
                            String.format("%.4f", midPrice));

                    notifyListeners(new BidAskEvent(symbol, bid, ask, timestamp));
                }
            } else if ("subscriptions".equals(messageType)) {
                log.info("[WebSocket] Subscription confirmed: {}", json.path("channels"));
            } else if ("error".equals(messageType)) {
                log.error("[WebSocket] Exchange error: {}", json.path("message").asText());
            }
        } catch (Exception e) {
            log.warn("[WebSocket] Failed to parse message: {}", e.getMessage());
        }
    }

    private void notifyListeners(BidAskEvent event) {
        for (MarketDataListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                log.error("Error notifying listener: {}", e.getMessage());
            }
        }
    }
}
