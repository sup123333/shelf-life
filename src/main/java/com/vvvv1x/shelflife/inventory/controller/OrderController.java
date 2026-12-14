package com.vvvv1x.shelflife.inventory.controller;

import com.vvvv1x.shelflife.inventory.dto.CreateOrderRequest;
import com.vvvv1x.shelflife.inventory.service.CreateOrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class OrderController {
    CreateOrderService createOrderService;

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> create(@RequestBody CreateOrderRequest request) {
        Long orderId = createOrderService.createOrder(request);
        return Map.of("id", orderId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidOrder(IllegalArgumentException exception) {
        return Map.of("message", exception.getMessage());
    }
}
