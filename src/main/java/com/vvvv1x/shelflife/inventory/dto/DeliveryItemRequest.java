package com.vvvv1x.shelflife.inventory.dto;

public record DeliveryItemRequest(Long ingredientId, Integer quantity, Integer shelfLifeDays) {}
