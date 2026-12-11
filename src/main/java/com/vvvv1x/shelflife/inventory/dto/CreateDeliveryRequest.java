package com.vvvv1x.shelflife.inventory.dto;

import java.time.LocalDate;
import java.util.List;

public record CreateDeliveryRequest(String deliveryNum, LocalDate receivedOn, List<DeliveryItemRequest> items) {
}
