package com.sanjay.multibank.model;

public record Candle(
        long time,
        double open,
        double high,
        double low,
        double close,
        long volume
) {}
