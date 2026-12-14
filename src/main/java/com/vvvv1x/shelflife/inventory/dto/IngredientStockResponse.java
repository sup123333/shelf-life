package com.vvvv1x.shelflife.inventory.dto;


public record IngredientStockResponse(
        Long ingredientId,
        String ingredientName,
        String unit,
        long totalQuantity,
        long availableQuantity,
        long expiredQuantity
) {
}