package com.sanjay.multibank.request;

import com.sanjay.multibank.model.BidAskEvent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record IngestRequest(
        @NotBlank(message = "Symbol must not be blank")
        String symbol,

        @NotNull(message = "Bid price is required")
        @Positive(message = "Bid price must be positive")
        double bid,

        @NotNull(message = "Ask price is required")
        @Positive(message = "Ask price must be positive")
        double ask,

        @NotNull(message = "Timestamp is required")
        @Positive(message = "Timestamp must be a positive UNIX time")
        long timestamp) {
        public BidAskEvent toEvent() {
        return new BidAskEvent(symbol, bid, ask, timestamp);
    }
}
