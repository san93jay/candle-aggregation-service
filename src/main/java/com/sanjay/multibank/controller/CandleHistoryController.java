package com.sanjay.multibank.controller;

import com.sanjay.multibank.exception.CandleNotFoundException;
import com.sanjay.multibank.model.Candle;
import com.sanjay.multibank.request.IngestRequest;
import com.sanjay.multibank.response.CandleHistoryResponse;
import com.sanjay.multibank.service.CandleAggregatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "History API", description = "Provides historical candlestick data")
public class CandleHistoryController {
    private static final Logger log = LoggerFactory.getLogger(CandleHistoryController.class);
    private final CandleAggregatorService candleAggregatorService;

    public CandleHistoryController(CandleAggregatorService candleAggregatorService) {
        this.candleAggregatorService = candleAggregatorService;
    }

    @GetMapping("/history")
    @Operation(summary = "Get historical candles",
            description = "Returns OHLCV data for a given symbol and interval")
    public ResponseEntity<CandleHistoryResponse> getHistory(
            @RequestParam String symbol,
            @RequestParam String interval,
            @RequestParam long from,
            @RequestParam long to
    ) {
        log.info("History query: symbol={} interval={} from={} to={}", symbol, interval, from, to);

        try {
            List<Candle> candles = candleAggregatorService.getHistory(symbol, interval, from, to);

            if (candles.isEmpty()) {
                return ResponseEntity.ok(CandleHistoryResponse.noData());
            }

            return ResponseEntity.ok(CandleHistoryResponse.from(candles));

        } catch (CandleNotFoundException e) {
            log.warn("Bad history request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(CandleHistoryResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/ingest")
    @Operation(summary = "add ingest candles",
            description = "added Ingest data into db")

    public ResponseEntity<String> ingest(@Valid @RequestBody IngestRequest request) {
        try {
            candleAggregatorService.ingest(request.toEvent());
            return ResponseEntity.accepted().body("accepted");
        } catch (CandleNotFoundException e) {
            return ResponseEntity.badRequest().body("error: "+ e.getMessage());
        }
    }
}
