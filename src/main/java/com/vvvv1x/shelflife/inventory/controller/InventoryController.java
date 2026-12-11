package com.vvvv1x.shelflife.inventory.controller;

import com.vvvv1x.shelflife.inventory.service.InventoryService;
import com.vvvv1x.shelflife.inventory.dto.CreateDeliveryRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InventoryController {
    InventoryService inventoryService;

    @PostMapping("/deliveries")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody CreateDeliveryRequest request){
        inventoryService.getDelivery(request);
    }
}
