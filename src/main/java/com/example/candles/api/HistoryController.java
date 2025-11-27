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
            description = "Retrieves OHLC candlestick data for a symbol, interval, and time range.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved candle data",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {"s":"ok","t":[1620000000],"o":[29500.5],"h":[29510.0],"l":[29490.0],"c":[29505.0],"v":[10]}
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

            @Parameter(description = "Start time (UNIX seconds)", example = "1700000000", required = true)
            @RequestParam long from,

            @Parameter(description = "End time (UNIX seconds)", example = "1700003600", required = true)
            @RequestParam long to
    ) {
        if (symbol == null || symbol.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("s", "error", "errmsg", "symbol is required and must not be blank"));
        }

        if (from <= 0 || to <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("s", "error", "errmsg", "from/to must be positive UNIX seconds (not milliseconds)"));
        }

        final Interval parsedInterval;
        try {
            parsedInterval = Interval.fromCode(interval);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("s", "error", "errmsg", "Invalid interval: " + interval +
                            ". Valid values are: 1s, 5s, 1m, 15m, 1h"));
        }

        List<Candle> candles = aggregationService.getHistory(symbol, parsedInterval, from, to);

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
