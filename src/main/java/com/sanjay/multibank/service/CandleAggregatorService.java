package com.sanjay.multibank.service;

import com.sanjay.multibank.model.BidAskEvent;
import com.sanjay.multibank.model.Candle;

import java.util.List;

public interface CandleAggregatorService {
    public void ingest(BidAskEvent event);
    List<Candle> getHistory(String symbol, String interval, long from, long to);
}
