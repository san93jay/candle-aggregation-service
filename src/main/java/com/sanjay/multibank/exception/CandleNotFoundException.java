package com.sanjay.multibank.exception;

public class CandleNotFoundException extends RuntimeException {
    public CandleNotFoundException(String message) {
        super(message);
    }
}

