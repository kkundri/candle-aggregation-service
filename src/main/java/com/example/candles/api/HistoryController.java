package com.example.candles.api;

import com.example.candles.model.Candle;
import com.example.candles.model.Interval;
import com.example.candles.service.CandleAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST API for historical candlestick data. Response format is TradingView-compatible.
 */
@RestController
@RequestMapping("/history")
@Tag(name = "History API", description = "Endpoints for retrieving historical candlestick data")
public class HistoryController {

    private final CandleAggregationService aggregationService;

    public HistoryController(CandleAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @Operation(summary = "Get historical candle data",
            description = "Retrieves OHLC candlestick data for a symbol, interval, and time range. " +
                    "If 'from' is not provided, defaults to current time - 5 minutes (300 seconds). " +
                    "If 'to' is not provided, defaults to current time - 2 seconds.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved candle data",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {"s":"ok","t":[1732700000],"o":[95500.5],"h":[95510.0],"l":[95490.0],"c":[95505.0],"v":[10]}
                                    """))),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    @GetMapping
    public ResponseEntity<?> getHistory(
            @Parameter(description = "Trading symbol", example = "BTC-USD", required = true)
            @RequestParam String symbol,

            @Parameter(description = "Candle interval", example = "1m", required = true,
                    schema = @Schema(allowableValues = {"1s", "5s", "1m", "15m", "1h"}))
            @RequestParam String interval,

            @Parameter(description = "Start time (UNIX seconds). Defaults to current time - 300 seconds (5 minutes). Example: 1732699700",
                    example = "1732699700")
            @RequestParam(required = false) Long from,

            @Parameter(description = "End time (UNIX seconds). Defaults . Example: 1832699998",
                    example = "1832699998")
            @RequestParam(required = false) Long to
    ) {
        if (symbol == null || symbol.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("s", "error", "errmsg", "symbol is required and must not be blank"));
        }

        final Interval parsedInterval;
        try {
            parsedInterval = Interval.fromCode(interval);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("s", "error", "errmsg", "Invalid interval: " + interval +
                            ". Valid values are: 1s, 5s, 1m, 15m, 1h"));
        }

        // Default 'to' to current time - 2 seconds if not provided
        long currentTimeSec = System.currentTimeMillis() / 1000;
        long toTime = (to != null && to > 0) ? to : (currentTimeSec - 2);

        // Default 'from' to current time - 5 minutes (300 seconds) if not provided
        long fromTime = (from != null && from > 0) ? from : (currentTimeSec - 300);

        List<Candle> candles = aggregationService.getHistory(symbol, parsedInterval, fromTime, toTime);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("s", "ok");
        response.put("t", candles.stream().map(Candle::time).toList());
        response.put("o", candles.stream().map(Candle::open).toList());
        response.put("h", candles.stream().map(Candle::high).toList());
        response.put("l", candles.stream().map(Candle::low).toList());
        response.put("c", candles.stream().map(Candle::close).toList());
        response.put("v", candles.stream().map(Candle::volume).toList());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get supported intervals")
    @Tag(name = "Metadata API")
    @GetMapping("/intervals")
    public ResponseEntity<?> getIntervals() {
        List<Map<String, Object>> intervals = Arrays.stream(Interval.values())
                .map(i -> Map.<String, Object>of("code", i.getCode(), "name", i.name(), "seconds", i.getSeconds()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("intervals", intervals));
    }

    @Operation(summary = "Get available symbols")
    @Tag(name = "Metadata API")
    @GetMapping("/symbols")
    public ResponseEntity<?> getSymbols() {
        return ResponseEntity.ok(Map.of("symbols", aggregationService.getAvailableSymbols()));
    }

    @Operation(summary = "Get service statistics")
    @Tag(name = "Metadata API")
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(aggregationService.getStats());
    }
}
