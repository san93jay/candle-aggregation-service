package com.sanjay.multibank.model;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class MutableCandle {
    private final long bucketSec;
    private double open;
    private double high;
    private double low;
    private double close;
    private final AtomicLong volume = new AtomicLong(0);
    private final ReentrantLock lock = new ReentrantLock();

    public MutableCandle(long bucketSec, double firstPrice) {
        this.bucketSec = bucketSec;
        this.open  = firstPrice;
        this.high  = firstPrice;
        this.low   = firstPrice;
        this.close = firstPrice;
        this.volume.set(1);
    }

    /**
     * Applies a new tick price to this candle. Thread-safe.
     */
    public void update(double price) {
        lock.lock();
        try {
            if (price > high) high = price;
            if (price < low)  low  = price;
            close = price;
        } finally {
            lock.unlock();
        }
        volume.incrementAndGet();
    }

    /**
     * Returns an immutable snapshot of the current candle state. Thread-safe.
     */
    public Candle snapshot() {
        lock.lock();
        try {
            return new Candle(bucketSec, open, high, low, close, volume.get());
        } finally {
            lock.unlock();
        }
    }

    public long getBucketSec() { return bucketSec; }
}
