package com.vvvv1x.shelflife.inventory.dto;

public record PurchaseSuggestionResponse(
        Long ingredientId,
        String ingredientName,
        String unit,
        long targetQuantity,
        long availableQuantity,
        long suggestedQuantity
) {
}