package com.sanjay.multibank.storage;

import com.sanjay.multibank.entity.CandleEntity;
import com.sanjay.multibank.enums.Interval;
import com.sanjay.multibank.model.Candle;
import com.sanjay.multibank.model.MutableCandle;
import com.sanjay.multibank.repository.CandleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class CandleStore {

    private static final Logger log = LoggerFactory.getLogger(CandleStore.class);

    private final CandleRepository repo;

    // Live candle per (symbol, interval) — updated on every tick, never hits the DB
    private final ConcurrentHashMap<String, ConcurrentHashMap<Interval, MutableCandle>> live =
            new ConcurrentHashMap<>();

    public CandleStore(CandleRepository repo) {
        this.repo = repo;
    }

    /**
     * Routes a tick to all six intervals for the given symbol.
     * Thread-safe; may be called from many producer threads simultaneously.
     */
    public void applyTick(String symbol, double price, long timestampMs) {
        for (Interval interval : Interval.values()) {
            applyTickForInterval(symbol, interval, price, timestampMs);
        }
    }

    private void applyTickForInterval(String symbol, Interval interval,
                                      double price, long timestampMs) {
        long bucketSec = interval.bucketSeconds(timestampMs);

        ConcurrentHashMap<Interval, MutableCandle> symbolLive =
                live.computeIfAbsent(symbol, s -> new ConcurrentHashMap<>());

        MutableCandle existing = symbolLive.get(interval);

        if (existing == null) {
            MutableCandle fresh = new MutableCandle(bucketSec, price);
            MutableCandle raced = symbolLive.putIfAbsent(interval, fresh);
            if (raced != null) {
                mergeOrRoll(symbol, interval, raced, bucketSec, price, symbolLive);
            }
        } else {
            mergeOrRoll(symbol, interval, existing, bucketSec, price, symbolLive);
        }
    }

    private void mergeOrRoll(String symbol, Interval interval, MutableCandle current,
                             long bucketSec, double price,
                             ConcurrentHashMap<Interval, MutableCandle> symbolLive) {
        if (current.getBucketSec() == bucketSec) {
            current.update(price);
        } else {
            // Bucket rolled — persist the old candle and open a new live one
            persistClosed(symbol, interval, current.snapshot());

            MutableCandle next = new MutableCandle(bucketSec, price);
            if (!symbolLive.replace(interval, current, next)) {
                MutableCandle winner = symbolLive.get(interval);
                if (winner != null) winner.update(price);
            }
        }
    }

    @Transactional
    public void persistClosed(String symbol, Interval interval, Candle candle) {
        String label = interval.getLabel();
        boolean exists = repo.findBySymbolAndIntervalLabelAndBucketSec(symbol, label, candle.time())
                .isPresent();
        if (!exists) {
            repo.save(CandleEntity.from(symbol, interval, candle));
            log.info("Persisted candle [{} {}] t={} o={} h={} l={} c={} v={}",
                    symbol, label,
                    candle.time(), candle.open(), candle.high(),
                    candle.low(),  candle.close(), candle.volume());
        }
    }

    /**
     * Returns candles for the given range.
     * @param symbol   Trading pair
     * @param interval Timeframe
     * @param fromSec  Range start in Unix seconds (inclusive)
     * @param toSec    Range end   in Unix seconds (inclusive)
     * @return Sorted list of candles, oldest first
     */
    public List<Candle> query(String symbol, Interval interval, long fromSec, long toSec) {
        // 1. Closed candles from PostgreSQL
        List<Candle> result = new ArrayList<>(
                repo.findByRange(symbol, interval.getLabel(), fromSec, toSec)
                        .stream()
                        .map(CandleEntity::toCandle)
                        .toList()
        );

        // 2. Live (open) candle — include snapshot if it falls in the range
        Optional.ofNullable(live.get(symbol))
                .map(m -> m.get(interval))
                .ifPresent(liveCandle -> {
                    if (liveCandle.getBucketSec() >= fromSec && liveCandle.getBucketSec() <= toSec) {
                        Candle snap = liveCandle.snapshot();
                        boolean alreadyInDb = result.stream().anyMatch(c -> c.time() == snap.time());
                        if (!alreadyInDb) result.add(snap);
                    }
                });

        result.sort(Comparator.comparingLong(Candle::time));
        return result;
    }

    /** Returns the set of symbols currently tracked (has at least one live bucket). */
    public Set<String> knownSymbols() {
        return Collections.unmodifiableSet(live.keySet());
    }

}
