package com.sanjay.multibank.service;

import com.sanjay.multibank.model.BidAskEvent;
import com.sanjay.multibank.model.Candle;
import com.sanjay.multibank.repository.CandleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class CandleAggregatorServiceTest {

    @Autowired
    private CandleAggregatorService service;

    @Autowired
    private CandleRepository repo;

    @BeforeEach
    void setUp() {
        repo.deleteAll();
    }

    @Test
    @DisplayName("Ingest events and retrieve via getHistory")
    void ingestAndQuery() {
        long baseMs = 1_620_000_030_000L; // well within a 1m bucket
        service.ingest(new BidAskEvent("BTC-USD", 29_498.0, 29_502.0, baseMs));
        service.ingest(new BidAskEvent("BTC-USD", 29_508.0, 29_512.0, baseMs + 1_000));

        // Expected mid-prices: 29_500.0, 29_510.0
        List<Candle> candles = service.getHistory("BTC-USD", "1m",
                1_620_000_000L, 1_620_000_060L);

        assertThat(candles).hasSize(1);
        Candle c = candles.get(0);
        assertThat(c.open()).isEqualTo(29_500.0);
        assertThat(c.close()).isEqualTo(29_510.0);
        assertThat(c.high()).isEqualTo(29_510.0);
        assertThat(c.low()).isEqualTo(29_500.0);
        assertThat(c.volume()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Unknown interval throws IllegalArgumentException")
    void unknownInterval() {
        assertThatThrownBy(() -> service.getHistory("BTC-USD", "99x", 0, 100))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported interval");
    }

    @Test
    @DisplayName("from > to throws IllegalArgumentException")
    void invalidRange() {
        assertThatThrownBy(() -> service.getHistory("BTC-USD", "1m", 1000, 500))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("from");
    }

    @Test
    @DisplayName("No data in range returns empty list")
    void noDataInRange() {
        List<Candle> candles = service.getHistory("BTC-USD", "1m", 1_000_000L, 1_000_060L);
        assertThat(candles).isEmpty();
    }

    @Test
    @DisplayName("Mid-price calculation is correct")
    void midPriceCalculation() {
        // bid=100, ask=200 → mid=150
        service.ingest(new BidAskEvent("ETH-USD", 100.0, 200.0, 1_620_000_030_000L));
        List<Candle> candles = service.getHistory("ETH-USD", "1m",
                1_620_000_000L, 1_620_000_060L);
        assertThat(candles).hasSize(1);
        assertThat(candles.get(0).open()).isEqualTo(150.0);
    }
}
