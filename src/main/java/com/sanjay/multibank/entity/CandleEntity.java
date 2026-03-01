package com.sanjay.multibank.entity;
import com.sanjay.multibank.model.Candle;
import jakarta.persistence.*;
import com.sanjay.multibank.enums.Interval;

@Entity
@Table(
        name = "candles",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_candle",
                columnNames = {"symbol", "interval_label", "bucket_sec"}
        ),
        indexes = {
                @Index(name = "idx_candle_lookup", columnList = "symbol, interval_label, bucket_sec")
        }
)
public class CandleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    /** Stored as the interval label string (e.g. "1m") to keep schema simple. */
    @Column(name = "interval_label", nullable = false, length = 5)
    private String intervalLabel;

    /** Candle open-time in Unix seconds. */
    @Column(nullable = false)
    private long bucketSec;

    @Column(nullable = false)
    private double open;

    @Column(nullable = false)
    private double high;

    @Column(nullable = false)
    private double low;

    @Column(nullable = false)
    private double close;

    @Column(nullable = false)
    private long volume;

    public CandleEntity() {}

    public CandleEntity(String symbol, Interval interval, long bucketSec,
                        double open, double high, double low, double close, long volume) {
        this.symbol        = symbol;
        this.intervalLabel = interval.getLabel();
        this.bucketSec     = bucketSec;
        this.open          = open;
        this.high          = high;
        this.low           = low;
        this.close         = close;
        this.volume        = volume;
    }

    /** Convenience factory from a domain {@link Candle}. */
    public static CandleEntity from(String symbol, Interval interval, Candle candle) {
        return new CandleEntity(symbol, interval,
                candle.time(), candle.open(), candle.high(),
                candle.low(), candle.close(), candle.volume());
    }

    /** Converts this entity back to the immutable domain record. */
    public Candle toCandle() {
        return new Candle(bucketSec, open, high, low, close, volume);
    }


    public Long   getId()           { return id; }
    public String getSymbol()       { return symbol; }
    public String getIntervalLabel(){ return intervalLabel; }
    public long   getBucketSec()    { return bucketSec; }
    public double getOpen()         { return open; }
    public double getHigh()         { return high; }
    public double getLow()          { return low; }
    public double getClose()        { return close; }
    public long   getVolume()       { return volume; }
}

