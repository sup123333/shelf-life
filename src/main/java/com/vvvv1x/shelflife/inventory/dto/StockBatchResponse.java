package com.vvvv1x.shelflife.inventory.dto;

import java.time.Instant;

public record StockBatchResponse(Long id, String ingredientName, Integer remainingQuantity, String unit,
                                 Instant expiresAt) {}

