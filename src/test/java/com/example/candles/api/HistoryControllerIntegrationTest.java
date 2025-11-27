package com.example.candles.api;

import com.example.candles.model.BidAskEvent;
import com.example.candles.service.CandleAggregationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("HistoryController Integration Tests")
class HistoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandleAggregationService aggregationService;

    private long testTimestamp;

    @BeforeEach
    void setUp() {
        testTimestamp = (System.currentTimeMillis() / 60000) * 60000;
        aggregationService.onBidAsk(new BidAskEvent("TEST-USD", 100.0, 102.0, testTimestamp));
        aggregationService.onBidAsk(new BidAskEvent("TEST-USD", 105.0, 107.0, testTimestamp + 1000));
        aggregationService.onBidAsk(new BidAskEvent("TEST-USD", 95.0, 97.0, testTimestamp + 2000));
    }

    @Test
    @DisplayName("Should return aggregated candles")
    void shouldReturnAggregatedCandles() throws Exception {
        long fromSec = testTimestamp / 1000;

        mockMvc.perform(get("/history")
                        .param("symbol", "TEST-USD")
                        .param("interval", "1m")
                        .param("from", String.valueOf(fromSec))
                        .param("to", String.valueOf(fromSec + 60)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.s", is("ok")))
                .andExpect(jsonPath("$.t", hasSize(1)))
                .andExpect(jsonPath("$.o[0]", is(101.0)))
                .andExpect(jsonPath("$.h[0]", is(106.0)))
                .andExpect(jsonPath("$.l[0]", is(96.0)))
                .andExpect(jsonPath("$.v[0]", is(3)));
    }

    @Test
    @DisplayName("Should return empty for unknown symbol")
    void shouldReturnEmptyForUnknown() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol", "UNKNOWN")
                        .param("interval", "1m")
                        .param("from", "1620000000")
                        .param("to", "1620000060"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s", is("ok")))
                .andExpect(jsonPath("$.t", hasSize(0)));
    }
}
