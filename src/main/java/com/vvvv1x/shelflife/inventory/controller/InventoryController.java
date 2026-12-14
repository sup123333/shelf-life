package com.vvvv1x.shelflife.inventory.controller;

import com.vvvv1x.shelflife.inventory.dto.StockBatchResponse;
import com.vvvv1x.shelflife.inventory.dto.StopListItemResponse;
import com.vvvv1x.shelflife.inventory.service.InventoryService;
import com.vvvv1x.shelflife.inventory.dto.CreateDeliveryRequest;
import com.vvvv1x.shelflife.inventory.service.StockBatchService;
import com.vvvv1x.shelflife.inventory.service.StopListService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InventoryController {
    InventoryService inventoryService;
    StockBatchService stockBatchService;
    StopListService stopListService;

    @PostMapping("/deliveries")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody CreateDeliveryRequest request){
        inventoryService.getDelivery(request);
    }

    @GetMapping("/inventory/batches")
    List<StockBatchResponse> getAll(){
        return stockBatchService.batchReader();
    }

    @GetMapping("/inventory/stop-list")
    public List<StopListItemResponse> getStopList() {
        return stopListService.getStopList();
    }
}
