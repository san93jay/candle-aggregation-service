package com.sanjay.multibank.utils;

import com.sanjay.multibank.entity.CandleEntity;
import com.sanjay.multibank.model.Candle;

import java.util.List;
import java.util.stream.Collectors;

public class CandleMapper {
    public static Candle toDomain(CandleEntity entity) {
        return new Candle(
                entity.getBucketSec(),
                entity.getOpen(),
                entity.getHigh(),
                entity.getLow(),
                entity.getClose(),
                entity.getVolume()
        );
    }

    public static List<Candle> toDomainList(List<CandleEntity> entities) {
        return entities.stream()
                .map(CandleMapper::toDomain)
                .collect(Collectors.toList());
    }
}
