package com.sanjay.multibank.controller;

import com.sanjay.multibank.model.BidAskEvent;
import com.sanjay.multibank.service.CandleAggregatorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HistoryControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired
    CandleAggregatorService aggregator;

    @Test
    @DisplayName("GET /history returns ok with candles in range")
    void historyReturnsOk() throws Exception {
        // Seed some data
        aggregator.ingest(new BidAskEvent("BTC-USD", 29_498.0, 29_502.0, 1_620_000_030_000L));

        mockMvc.perform(get("/history")
                        .param("symbol",   "BTC-USD")
                        .param("interval", "1m")
                        .param("from",     "1620000000")
                        .param("to",       "1620000060"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s").value("ok"))
                .andExpect(jsonPath("$.t").isArray())
                .andExpect(jsonPath("$.o").isArray())
                .andExpect(jsonPath("$.v").isArray());
    }

    @Test
    @DisplayName("GET /history returns no_data when range is empty")
    void historyNoData() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol",   "UNKNOWN-PAIR")
                        .param("interval", "1m")
                        .param("from",     "1000000")
                        .param("to",       "1000060"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s").value(org.hamcrest.Matchers.startsWith("no_data")))
                .andExpect(jsonPath("$.t").isArray())
                .andExpect(jsonPath("$.o").isArray())
                .andExpect(jsonPath("$.h").isArray())
                .andExpect(jsonPath("$.l").isArray())
                .andExpect(jsonPath("$.c").isArray())
                .andExpect(jsonPath("$.v").isArray());

    }

    @Test
    @DisplayName("GET /history with bad interval returns 400 with error status")
    void historyBadInterval() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol",   "BTC-USD")
                        .param("interval", "99x")
                        .param("from",     "1000000")
                        .param("to",       "1000060"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Unsupported interval")));

}

    @Test
    @DisplayName("POST /ingest accepts a valid event")
    void ingestEndpoint() throws Exception {
        mockMvc.perform(post("/ingest")
                        .contentType("application/json")
                        .content("""
                                {
                                  "symbol": "ETH-USD",
                                  "bid": 3498.0,
                                  "ask": 3502.0,
                                  "timestamp": 1620000030000
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(content().string("accepted"));
    }

    @Test
    @DisplayName("GET /actuator/health returns UP")
    void actuatorHealth() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
