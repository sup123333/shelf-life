package com.vvvv1x.shelflife.inventory.dto;

public record StockBatchExpiryResponse(StockBatchResponse batch, ExpiryStatus status, long minutesLeft) {
    public enum ExpiryStatus {
        EXPIRING_SOON,
        EXPIRED
    }
}