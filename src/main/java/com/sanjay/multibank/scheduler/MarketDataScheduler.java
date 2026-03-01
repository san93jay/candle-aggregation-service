package com.sanjay.multibank.scheduler;

import com.sanjay.multibank.model.BidAskEvent;
import com.sanjay.multibank.service.CandleAggregatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MarketDataScheduler {
    private static final Logger log = LoggerFactory.getLogger(MarketDataScheduler.class);
    private static final List<String> SYMBOLS = List.of("BTC-USD", "ETH-USD", "SOL-USD");

    private static final Map<String, Double> BASE_PRICES = Map.of(
            "BTC-USD", 65_000.0,
            "ETH-USD",  3_500.0,
            "SOL-USD",    180.0
    );

    /** Typical spread as a fraction of mid-price. */
    private static final double SPREAD_FRACTION = 0.0002;

    /** Max random-walk step as a fraction of mid-price per tick. */
    private static final double WALK_FRACTION = 0.001;

    private final CandleAggregatorService aggregator;
    private final Random random = new Random();

    // Maintain running mid-prices per symbol so the walk is continuous
    private final ConcurrentHashMap<String, Double> midPrices = new ConcurrentHashMap<>();

    public MarketDataScheduler(CandleAggregatorService aggregator) {
        this.aggregator = aggregator;
        BASE_PRICES.forEach(midPrices::put);
    }

    /**
     * Fires every 700 ms, emitting one event per symbol (~5 ticks/sec/symbol).
     * Adjust fixedDelay to tune throughput.
     */
    @Scheduled(fixedDelay = 700)
    public void emitTick() {
        log.info("---------------Scheduler started-------------");
        long now = System.currentTimeMillis()/ 1000;
        for (String symbol : SYMBOLS) {
            double mid = nextMidPrice(symbol);
            double spread = mid * SPREAD_FRACTION;
            double bid = mid - spread / 2.0;
            double ask = mid + spread / 2.0;

            BidAskEvent event = new BidAskEvent(symbol, bid, ask, now);
            aggregator.ingest(event);
            log.info("Emitted {} "+symbol +" bid= "+ bid +" ask="+ask);
           log.info("---------------Scheduler finished-------------");
        }
    }

    private double nextMidPrice(String symbol) {
        return midPrices.compute(symbol, (s, current) -> {
            if (current == null) return BASE_PRICES.getOrDefault(s, 100.0);
            double step = current * WALK_FRACTION * (random.nextDouble() * 2 - 1);
            return Math.max(current + step, 0.01); // price floor
        });
    }
}
