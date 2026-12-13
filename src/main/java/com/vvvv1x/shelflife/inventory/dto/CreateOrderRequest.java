package com.vvvv1x.shelflife.inventory.dto;

import java.util.List;

public record CreateOrderRequest(List<OrderItemRequest> items) {

}
