package com.sanjay.multibank.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sanjay.multibank.model.Candle;

import java.util.List;


public record CandleHistoryResponse (
            @JsonProperty("s") String status,
            @JsonProperty("t") long[]   time,
            @JsonProperty("o") double[] open,
            @JsonProperty("h") double[] high,
            @JsonProperty("l") double[] low,
            @JsonProperty("c") double[] close,
            @JsonProperty("v") long[]   volume
    ) {
        /** Factory: builds the response from a sorted list of candles. */
        public static CandleHistoryResponse from(List<Candle> candles) {
            int n = candles.size();
            long[]   t = new long[n];
            double[] o = new double[n];
            double[] h = new double[n];
            double[] l = new double[n];
            double[] c = new double[n];
            long[]   v = new long[n];

            for (int i = 0; i < n; i++) {
                Candle candle = candles.get(i);
                t[i] = candle.time();
                o[i] = candle.open();
                h[i] = candle.high();
                l[i] = candle.low();
                c[i] = candle.close();
                v[i] = candle.volume();
            }

            return new CandleHistoryResponse("ok", t, o, h, l, c, v);
        }

        /** Factory: empty response (no data in range). */
        public static CandleHistoryResponse noData() {
            return new CandleHistoryResponse("no_data",
                    new long[0], new double[0], new double[0],
                    new double[0], new double[0], new long[0]);
        }

        /** Factory: error response. */
        public static CandleHistoryResponse error(String message) {
            return new CandleHistoryResponse("error: " + message,
                    new long[0], new double[0], new double[0],
                    new double[0], new double[0], new long[0]);
        }
}
