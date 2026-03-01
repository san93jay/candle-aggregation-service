package com.sanjay.multibank.service.impl;

import com.sanjay.multibank.enums.Interval;
import com.sanjay.multibank.model.BidAskEvent;
import com.sanjay.multibank.model.Candle;
import com.sanjay.multibank.model.MutableCandle;
import com.sanjay.multibank.service.CandleAggregatorService;

import com.sanjay.multibank.storage.CandleStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CandleAggregatorServiceImpl implements CandleAggregatorService {
    private static final Logger log = LoggerFactory.getLogger(CandleAggregatorServiceImpl.class);
    private final CandleStore candleStore;
    // Live candle per (symbol, interval) — updated on every tick, never hits the DB
    private final ConcurrentHashMap<String, ConcurrentHashMap<Interval, MutableCandle>> live =
            new ConcurrentHashMap<>();

    public CandleAggregatorServiceImpl(CandleStore candleStore) {
        this.candleStore = candleStore;

    }

    @Override
    public void ingest(BidAskEvent event) {
        log.trace("Ingesting event: symbol={} bid={} ask={} ts={}",
                event.symbol(), event.bid(), event.ask(), event.timestamp());
        candleStore.applyTick(event.symbol(), event.midPrice(), event.timestamp());

    }

    @Override
    public List<Candle> getHistory(String symbol, String interval, long from, long to) {
        Interval iv = Interval.fromLabel(interval)
                .orElseThrow(() -> new IllegalArgumentException(
                       "Unsupported interval:"+ interval + ". Supported: 1s, 5s, 1m, 5m, 15m, 1h"));

        if (from > to) {
            throw new IllegalArgumentException("'from' must be <= 'to'");
        }
       return  candleStore.query(symbol, iv, from, to);
    }
}
