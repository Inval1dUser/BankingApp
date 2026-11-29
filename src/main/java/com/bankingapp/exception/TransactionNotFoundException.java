package com.bankingapp.exception;

/**
 * Thrown when a requested transaction does not exist.
 */
public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException() {
        super("tx not found - did you run sample_data.sql?");
    }
}
