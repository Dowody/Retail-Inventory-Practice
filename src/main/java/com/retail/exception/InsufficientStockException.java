package com.retail.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(int available, int requested) {
        super("Cannot remove " + requested + " items, only " + available + " available");
    }
}
