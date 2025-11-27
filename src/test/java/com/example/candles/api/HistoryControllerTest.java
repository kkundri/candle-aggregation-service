package com.example.candles.api;

import com.example.candles.model.Candle;
import com.example.candles.model.Interval;
import com.example.candles.service.CandleAggregationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HistoryController.class)
@DisplayName("HistoryController Tests")
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandleAggregationService aggregationService;

    @Test
    @DisplayName("Should return candles in TradingView format")
    void shouldReturnTradingViewFormat() throws Exception {
        List<Candle> candles = List.of(
                new Candle(1620000000L, 30000.0, 30100.0, 29900.0, 30050.0, 100L)
        );
        when(aggregationService.getHistory(eq("BTC-USD"), eq(Interval.ONE_MIN), eq(1620000000L), eq(1620000060L)))
                .thenReturn(candles);

        mockMvc.perform(get("/history")
                        .param("symbol", "BTC-USD")
                        .param("interval", "1m")
                        .param("from", "1620000000")
                        .param("to", "1620000060"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.s", is("ok")))
                .andExpect(jsonPath("$.t[0]", is(1620000000)))
                .andExpect(jsonPath("$.o[0]", is(30000.0)))
                .andExpect(jsonPath("$.h[0]", is(30100.0)))
                .andExpect(jsonPath("$.l[0]", is(29900.0)))
                .andExpect(jsonPath("$.c[0]", is(30050.0)))
                .andExpect(jsonPath("$.v[0]", is(100)));
    }

    @Test
    @DisplayName("Should return empty arrays when no data")
    void shouldReturnEmptyArrays() throws Exception {
        when(aggregationService.getHistory(any(), any(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/history")
                        .param("symbol", "BTC-USD")
                        .param("interval", "1m")
                        .param("from", "1620000000")
                        .param("to", "1620000060"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s", is("ok")))
                .andExpect(jsonPath("$.t", hasSize(0)));
    }

    @Test
    @DisplayName("Should return 400 for invalid interval")
    void shouldReturn400ForInvalidInterval() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol", "BTC-USD")
                        .param("interval", "2m")
                        .param("from", "1620000000")
                        .param("to", "1620000060"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.s", is("error")));
    }

    @Test
    @DisplayName("Should return 400 for blank symbol")
    void shouldReturn400ForBlankSymbol() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol", "   ")
                        .param("interval", "1m")
                        .param("from", "1620000000")
                        .param("to", "1620000060"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.s", is("error")));
    }

    @Test
    @DisplayName("Should pass correct parameters to service")
    void shouldPassCorrectParameters() throws Exception {
        when(aggregationService.getHistory(any(), any(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/history")
                        .param("symbol", "ETH-USD")
                        .param("interval", "15m")
                        .param("from", "1620000000")
                        .param("to", "1620003600"))
                .andExpect(status().isOk());

        verify(aggregationService).getHistory(eq("ETH-USD"), eq(Interval.FIFTEEN_MIN), eq(1620000000L), eq(1620003600L));
    }
}
