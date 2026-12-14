package com.vvvv1x.shelflife.inventory.exception;

public class OrderUnavailableException extends IllegalArgumentException {

    public OrderUnavailableException(String message) {
        super(message);
    }
}
