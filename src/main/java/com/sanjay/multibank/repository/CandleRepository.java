package com.sanjay.multibank.repository;

import com.sanjay.multibank.entity.CandleEntity;
import com.sanjay.multibank.enums.Interval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandleRepository extends JpaRepository<CandleEntity, Long> {
    @Query("""
        SELECT c FROM CandleEntity c
        WHERE c.symbol       = :symbol
          AND c.intervalLabel = :intervalLabel
          AND c.bucketSec    >= :fromSec
          AND c.bucketSec    <= :toSec
        ORDER BY c.bucketSec ASC
    """)
    List<CandleEntity> findByRange(
            @Param("symbol")        String symbol,
            @Param("intervalLabel") String intervalLabel,
            @Param("fromSec")       long   fromSec,
            @Param("toSec")         long   toSec
    );

    /**
     * Used to check whether a closed candle already exists for a given bucket
     * before performing an upsert.
     */
    Optional<CandleEntity> findBySymbolAndIntervalLabelAndBucketSec(
            String symbol, String intervalLabel, long bucketSec);

    //List<CandleEntity> findBySymbolAndIntervalAndTimeBetween(String symbol, Interval interval, long from, long to);
}
