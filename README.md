## Candle Aggregation Service

Backend Java service that ingests real-time bid/ask market data, aggregates it into OHLC candlesticks, and exposes a REST API for historical data.

---

## 🚀 Quick Start (3 Steps)

### Step 1: Prerequisites
- Java 17+ installed (`java -version`)
- Maven 3.6+ installed (`mvn -version`)

### Step 2: Run the Application

**Option A: Using Maven**
```bash
cd candle-aggregation-service
mvn spring-boot:run
```

**Option B: Using IDE**
1. Open project in IntelliJ IDEA / Eclipse / VS Code
2. Navigate to `src/main/java/com/example/candles/CandleAggregationServiceApplication.java`
3. Right-click → Run 'CandleAggregationServiceApplication'

**Option C: Using JAR**
```bash
mvn clean package -DskipTests
java -jar target/candle-aggregation-service-0.0.1-SNAPSHOT.jar
```

### Step 3: Open in Browser
- **Chart UI**: http://localhost:8080
- **Swagger API**: http://localhost:8080/swagger-ui.html

That's it! The service connects to Coinbase WebSocket and starts receiving live BTC-USD and ETH-USD data.

---

### Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3 (Web, Actuator)
- **Build Tool**: Maven
- **Storage**: In-memory concurrent maps (per symbol + interval + time bucket)
- **Charts**: TradingView Lightweight Charts (frontend)
- **API Docs**: Swagger / OpenAPI 3 (SpringDoc)

---

## 🚀 Quick Start URLs

After starting the application, access these URLs:

| URL | Description |
|-----|-------------|
| [http://localhost:8080](http://localhost:8080) | 📊 **Candlestick Chart** - Live trading chart UI |
| [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | 📖 **Swagger UI** - Interactive API documentation |
| [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) | 📄 **OpenAPI JSON** - API specification (JSON) |
| [http://localhost:8080/v3/api-docs.yaml](http://localhost:8080/v3/api-docs.yaml) | 📄 **OpenAPI YAML** - API specification (YAML) |
| [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | ❤️ **Health Check** - Service health status |

---

## 📖 Swagger API Documentation

### Accessing Swagger UI

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

### Swagger UI Features

| Feature | Description |
|---------|-------------|
| **Try It Out** | Execute API calls directly from the browser |
| **Request Examples** | Pre-filled example values for all parameters |
| **Response Schema** | Detailed JSON schema for all responses |
| **Error Codes** | Documentation of all possible error responses |
| **Model Definitions** | Schema definitions for Candle, Interval, etc. |

### Swagger UI Screenshot

```
┌────────────────────────────────────────────────────────────────────┐
│  🔷 Candle Aggregation Service API                           v1.0.0│
├────────────────────────────────────────────────────────────────────┤
│                                                                    │
│  📁 History API                                                    │
│  ├─ GET /history          Get historical candle data               │
│  │   Parameters: symbol, interval, from, to                        │
│  │   [Try it out]                                                  │
│  │                                                                 │
│  📁 Metadata API                                                   │
│  ├─ GET /history/intervals   Get supported intervals               │
│  ├─ GET /history/symbols     Get available symbols                 │
│                                                                    │
│  📁 Schemas                                                        │
│  ├─ Candle { time, open, high, low, close, volume }               │
│                                                                    │
└────────────────────────────────────────────────────────────────────┘
```

### Using "Try It Out"

1. Open Swagger UI at `http://localhost:8080/swagger-ui.html`
2. Click on `GET /history` endpoint
3. Click **"Try it out"** button
4. Fill in the parameters:
   - `symbol`: `BTC-USD`
   - `interval`: `1m`
   - `from`: `1700000000`
   - `to`: `1700003600`
5. Click **"Execute"**
6. View the response with candle data

---

## 📊 Candlestick Chart Viewer

### Accessing the Chart

After starting the application, open your browser and navigate to:

```
http://localhost:8080
```

### Chart Interface Overview

The chart displays a simplified view with candlesticks, time axis, and volume bars:

```
┌─────────────────────────────────────────────────────────────────┐
│ [BTC-USD ▼]  43,500.00   [1s][5s][1m][15m][1H] [Range▼] [↻] [Auto]│  ← Controls
├─────────────────────────────────────────────────────────────────┤
│                                                        │43550.00│
│        ┌───┐                                           │        │
│        │ █ │     ┌───┐           ┌───┐                │43500.00│
│        │ █ │     │ █ │    ───    │ █ │   ← Candles    │        │
│        │ █ │     │ █ │           │ █ │                │43450.00│
│        └───┘     └───┘           └───┘                │        │
│                                                        │43400.00│  ← Price
│  ▄▄▄▄▄▄▄▄▄▄     ▄▄▄▄▄▄▄         ▄▄▄▄▄▄▄▄  ← Volume    │        │
├─────────────────────────────────────────────────────────────────┤
│  29 Jul 12:00    29 Jul 18:00    1 Aug 00:00    1 Aug 06:00     │  ← Time
├─────────────────────────────────────────────────────────────────┤
│ ● Connected          Candles: 60 | Volume: 2.5K       15:30:45  │  ← Status
└─────────────────────────────────────────────────────────────────┘
```

### Chart Components

| Component | Description |
|-----------|-------------|
| **Candlesticks** | Green (bullish) when close > open, Red (bearish) when close < open |
| **Volume Bars** | Histogram at bottom showing tick count per candle |
| **Time Axis** | Horizontal axis showing date/time |
| **Price Scale** | Vertical axis on right showing price levels |

### Controls

| Control | Description |
|---------|-------------|
| **Symbol Dropdown** | Select trading pair (BTC-USD, ETH-USD) |
| **Interval Buttons** | 1s, 5s, 1m, 15m, 1H timeframes |
| **Range Dropdown** | Data range: 5 Min, 15 Min, 1 Hour, 1 Day |
| **Refresh Button** | Manual data refresh |
| **Auto Button** | Toggle auto-refresh (every 2 seconds) |

### Status Bar

| Element | Description |
|---------|-------------|
| **Status Dot** | Green = connected, Red = error |
| **Candles Count** | Number of candles displayed |
| **Volume** | Total tick volume |
| **Time** | Current local time |

### Candlestick Visual Representation

```
         │
         │  ← Upper Wick (High - max(Open, Close))
       ┌─┴─┐
       │   │ ← Body (between Open and Close)
       │   │   🟢 Green if Close > Open (Bullish)
       │   │   🔴 Red if Close < Open (Bearish)
       └─┬─┘
         │  ← Lower Wick (min(Open, Close) - Low)
         │
```

| Part | Description |
|------|-------------|
| **Upper Wick** | Line from body top to High price |
| **Body** | Rectangle between Open and Close |
| **Lower Wick** | Line from body bottom to Low price |
| **Green Body** | Bullish candle (Close > Open) |
| **Red Body** | Bearish candle (Close < Open) |

### Volume Bars

Volume bars appear at the bottom of the chart:

- **Green bars**: Volume for bullish candles (close > open)
- **Red bars**: Volume for bearish candles (close < open)
- **Height**: Proportional to tick count (synthetic volume)

### Supported Symbols

| Symbol | Description |
|--------|-------------|
| `BTC-USD` | Bitcoin/USD |
| `ETH-USD` | Ethereum/USD |

*Additional symbols can be configured in `application.yml`*

### Supported Intervals

| Code | Duration | Use Case |
|------|----------|----------|
| `1s` | 1 second | High-frequency trading |
| `5s` | 5 seconds | Scalping |
| `1m` | 1 minute | Day trading |
| `15m` | 15 minutes | Swing trading |
| `1h` | 1 hour | Position trading |

### Color Scheme

| Element | Color | Hex |
|---------|-------|-----|
| Bullish Candle | Green | `#26a69a` |
| Bearish Candle | Red | `#ef5350` |
| Volume (Bullish) | Green 50% | `rgba(38,166,154,0.5)` |
| Volume (Bearish) | Red 50% | `rgba(239,83,80,0.5)` |
| Background | Dark | `#131722` |
| Grid | Dark Gray | `#1e222d` |

---
![img.png](img.png)
## Domain Model

### BidAskEvent

Input market data event:

```java
record BidAskEvent(String symbol, double bid, double ask, long timestamp) {}
```

| Field | Type | Description |
|-------|------|-------------|
| `symbol` | String | Trading symbol (e.g., "BTC-USD", "NIFTY50") |
| `bid` | double | Best bid price (buyer's highest offer) |
| `ask` | double | Best ask price (seller's lowest offer) |
| `timestamp` | long | UNIX epoch **milliseconds** |

**Helper Methods:**
- `midPrice()` → `(bid + ask) / 2.0`
- `spread()` → `ask - bid`

### Candle

Aggregated OHLC candlestick:

```java
record Candle(long time, double open, double high, double low, double close, long volume) {}
```

| Field | Type | Description |
|-------|------|-------------|
| `time` | long | Bucket start in UNIX **seconds** |
| `open` | double | First price in the bucket |
| `high` | double | Highest price in the bucket |
| `low` | double | Lowest price in the bucket |
| `close` | double | Last price in the bucket |
| `volume` | long | Synthetic volume (tick count) |

**Helper Methods:**
- `isBullish()` → `close > open`
- `isBearish()` → `close < open`
- `range()` → `high - low`
- `bodySize()` → `Math.abs(close - open)`

### Interval

Supported candle time intervals:

```java
public enum Interval {
    ONE_SEC("1s", 1),
    FIVE_SEC("5s", 5),
    ONE_MIN("1m", 60),
    FIFTEEN_MIN("15m", 900),
    ONE_HOUR("1h", 3600);
}
```

---

## Stream Ingestion

The service supports multiple data source types for ingesting real-time or simulated market data:

### 1. Random Generator (Default)

Uses `RandomMarketDataSource` to generate simulated bid/ask events with a random-walk price model:

```yaml
market-data:
  source-type: random
  symbols: BTC-USD,ETH-USD,NIFTY50,NIFTYBANK,RELIANCE
  tick-interval-ms: 200
```

- Generates ~5 ticks per second per symbol
- Realistic price movements with configurable volatility
- Narrow bid/ask spread (5 basis points)

### 2. WebSocket Feed

Uses `WebSocketMarketDataSource` to connect to real exchange WebSocket feeds:

```yaml
market-data:
  source-type: websocket
  symbols: BTC-USD,ETH-USD
  websocket-url: wss://ws-feed.exchange.coinbase.com
```

Supported exchanges:
- **Coinbase**: `wss://ws-feed.exchange.coinbase.com`
- **Binance**: `wss://stream.binance.com:9443/ws`

### 3. Kafka Consumer

Use `KafkaMarketDataSource` for high-throughput Kafka-based ingestion:

```xml
<!-- Add to pom.xml -->
<dependency>
    <groupId>org.apache.kafka</groupId>
    <artifactId>kafka-clients</artifactId>
    <version>3.6.0</version>
</dependency>
```

Expected Kafka message format:
```json
{"symbol": "BTC-USD", "bid": 30000.50, "ask": 30001.25, "timestamp": 1620000000000}
```

### Custom Data Sources

Implement the `MarketDataSource` interface to add custom data sources:

```java
public interface MarketDataSource {
    void start();
    void stop();
    void addListener(MarketDataListener listener);
    void removeListener(MarketDataListener listener);
    boolean isRunning();
}
```

---

## How It Works

1. The configured **market data source** emits `BidAskEvent` records
2. Each event is passed to `CandleAggregationService`, which:
   - Computes the mid-price: `(bid + ask) / 2`
   - Calculates the time bucket for each interval
   - Updates or creates a `Candle` for that `(symbol, interval, bucketStart)` tuple
3. Candles are stored in in-memory concurrent maps
4. The REST API serves historical candle data to the chart frontend

### Bucket Calculation

```
Timestamp: 1700000045 seconds (10:00:45)

For 1-minute interval (60 seconds):
  bucketStart = (1700000045 / 60) * 60 = 1700000040 (10:00:00)

For 1-hour interval (3600 seconds):
  bucketStart = (1700000045 / 3600) * 3600 = 1699999200 (10:00:00)
```

### OHLC Aggregation Logic

```
New candle (first tick):
  Open = High = Low = Close = price
  Volume = 1

Update existing candle:
  Open = unchanged (first price)
  High = max(existing.high, price)
  Low = min(existing.low, price)
  Close = price (always latest)
  Volume = existing.volume + 1
```

---

## Build & Run

From the project root:

```bash
mvn spring-boot:run
```

Or build a jar:

```bash
mvn clean package
java -jar target/candle-aggregation-service-0.0.1-SNAPSHOT.jar
```

The service starts on **port 8080** by default.

---

## Configuration

Edit `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

market-data:
  source-type: random          # Options: random, websocket
  symbols: BTC-USD,ETH-USD     # Comma-separated symbols
  tick-interval-ms: 200        # For random source only
  websocket-url: ""            # For websocket source
```

---

## REST API

> 💡 **Tip**: Use Swagger UI for interactive API testing: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### GET /history

Retrieve historical candle data.

**Query Parameters:**

| Parameter | Required | Type | Description | Example |
|-----------|----------|------|-------------|---------|
| `symbol` | Yes | String | Trading symbol | `BTC-USD` |
| `interval` | Yes | String | Candle interval | `1m` |
| `from` | Yes | long | Start time (UNIX seconds) | `1620000000` |
| `to` | Yes | long | End time (UNIX seconds) | `1620000600` |

**Example Request:**

```bash
curl "http://localhost:8080/history?symbol=BTC-USD&interval=1m&from=1620000000&to=1620000600"
```

**Example Response (TradingView Format):**

```json
{
  "s": "ok",
  "t": [1620000000, 1620000060],
  "o": [29500.5, 29501.0],
  "h": [29510.0, 29505.0],
  "l": [29490.0, 29500.0],
  "c": [29505.0, 29502.0],
  "v": [10, 8]
}
```

| Field | Description |
|-------|-------------|
| `s` | Status: "ok" for success, "error" for failure |
| `t` | Array of timestamps (UNIX seconds) |
| `o` | Array of open prices |
| `h` | Array of high prices |
| `l` | Array of low prices |
| `c` | Array of close prices |
| `v` | Array of volumes (tick counts) |

**Error Response:**

```json
{
  "s": "error",
  "errmsg": "Invalid interval: 2m. Valid values are: 1s, 5s, 1m, 15m, 1h"
}
```
Output - 
![img_1.png](img_1.png)
### GET /history/intervals

Get all supported intervals.

**Response:**

```json
{
  "intervals": [
    {"code": "1s", "name": "ONE_SEC", "seconds": 1},
    {"code": "5s", "name": "FIVE_SEC", "seconds": 5},
    {"code": "1m", "name": "ONE_MIN", "seconds": 60},
    {"code": "15m", "name": "FIFTEEN_MIN", "seconds": 900},
    {"code": "1h", "name": "ONE_HOUR", "seconds": 3600}
  ]
}
```

### GET /history/symbols

Get all symbols with data.

**Response:**

```json
{
  "symbols": ["BTC-USD", "ETH-USD", "NIFTY50"]
}
```

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     Stream Ingestion Layer                       │
├─────────────────────────────────────────────────────────────────┤
│              WebSocketMarketDataSource                           │
│              (Coinbase / Binance WebSocket feeds)                │
│                                                                  │
│  Extensible: Implement MarketDataSource interface for custom    │
│  sources (Kafka, random generator, other exchanges)             │
└────────────────────────────┬────────────────────────────────────┘
                             │ BidAskEvent
                             ▼
              ┌────────────────────────────┐
              │  CandleAggregationService  │
              │  - Mid-price calculation   │
              │  - Bucket calculation      │
              │  - OHLC aggregation        │
              │  - In-memory storage       │
              └─────────────┬──────────────┘
                            │ Candle
                            ▼
              ┌────────────────────────────┐
              │     HistoryController      │
              │     GET /history           │
              │     GET /history/intervals │
              │     GET /history/symbols   │
              └─────────────┬──────────────┘
                            │ TradingView JSON
                            ▼
              ┌────────────────────────────┐
              │   Candlestick Chart UI     │
              │   (TradingView Charts)     │
              │   http://localhost:8080    │
              └────────────────────────────┘
```

---

## Non-Functional Requirements

### 1. Performance ✅

| Requirement | Implementation |
|-------------|----------------|
| Handle high-frequency bid/ask updates | Uses lock-free `ConcurrentHashMap` and `ConcurrentSkipListMap` with atomic `compute()` operations |
| Multiple updates per second per symbol | Non-blocking concurrent data structures handle thousands of events/sec |
| Minimize latency in candle generation | O(1) bucket calculation, O(log n) candle updates |
| Fast history responses | `ConcurrentSkipListMap.subMap()` provides O(log n) range queries |

### 2. Scalability ✅

| Requirement | Implementation |
|-------------|----------------|
| Multiple symbols concurrently | Each symbol has independent storage maps - no cross-symbol locking |
| Multiple intervals concurrently | All 5 intervals updated in parallel per event |
| No blocking | `CopyOnWriteArrayList` for listeners, `ConcurrentHashMap` for storage |
| Time-aligned candle generation | Bucket calculation: `(timestamp / intervalSeconds) * intervalSeconds` handles delays |

### 3. Reliability ✅

| Requirement | Implementation |
|-------------|----------------|
| Thread-safe aggregation | `ConcurrentHashMap.compute()` for atomic read-modify-write |
| Thread-safe storage | `ConcurrentSkipListMap` for ordered, concurrent access |
| Safe startup | `MarketDataConfig` with `@Bean` lifecycle management |
| Safe shutdown | `@PreDestroy` gracefully stops WebSocket connections |
| Listener exception handling | Try-catch in `notifyListeners()` prevents cascade failures |

### 4. Maintainability ✅

| Requirement | Implementation |
|-------------|----------------|
| Clean code | Single responsibility: separate classes for model, service, API, stream |
| Modular code | Interface-based design: `MarketDataSource`, `MarketDataListener` |
| Unit tests | Tests for: `Candle`, `BidAskEvent`, `Interval`, `CandleAggregationService` |
| Integration tests | `HistoryControllerIntegrationTest`, `NiftyCandleAggregationTest` |
| Documentation | Comprehensive Javadoc on all public methods |

### 5. Observability ✅

| Requirement | Implementation |
|-------------|----------------|
| Logging for received events | `[EVENT]` logs at DEBUG level in `CandleAggregationService` |
| Logging for candle creation | `[CANDLE NEW]` logs at DEBUG level |
| Tick logging | `[TICK]` logs at INFO level in `WebSocketMarketDataSource` |
| Progress logging | `[STATS]` logs every 1000 events |
| Health check endpoint | `GET /actuator/health` (Spring Actuator) |
| Metrics endpoint | `GET /actuator/metrics` |
| Stats endpoint | `GET /history/stats` |

### 6. Extensibility ✅

| Requirement | Implementation |
|-------------|----------------|
| Easy to add timeframes | Add new value to `Interval` enum - automatically aggregated |
| Easy to add symbols | Configure in `application.yml` - no code changes |
| Decoupled ingestion | `MarketDataSource` interface - swap implementations freely |
| Decoupled calculation | `CandleAggregationService` is independent of data source |

---

## Observability Endpoints

| Endpoint | Description |
|----------|-------------|
| `GET /actuator/health` | Service health status |
| `GET /actuator/info` | Application info |
| `GET /actuator/metrics` | JVM and application metrics |
| `GET /history/stats` | Candle aggregation statistics |

**Example Stats Response:**

```json
{
  "totalEventsProcessed": 12500,
  "totalCandlesCreated": 450,
  "symbolCount": 2,
  "symbols": ["BTC-USD", "ETH-USD"]
}
```

---

## Notes & Extensions

- This implementation uses **in-memory storage** only and will lose data on restart.
- It is structured so that the storage layer (`CandleAggregationService`) can be swapped with:
  - A relational DB (PostgreSQL)
  - A time-series extension (TimescaleDB)
  - Or a dedicated time-series database
- Stream ingestion is fully pluggable via the `MarketDataSource` interface.
- The chart UI is served as a static HTML file from `src/main/resources/static/index.html`.
