package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.CreateOrderRequest;
import com.vvvv1x.shelflife.inventory.dto.OrderItemRequest;
import com.vvvv1x.shelflife.inventory.dto.StopListItemResponse;
import com.vvvv1x.shelflife.inventory.entity.Dish;
import com.vvvv1x.shelflife.inventory.exception.OrderUnavailableException;
import com.vvvv1x.shelflife.inventory.repository.DishRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class StopListService {
    DishRepository dishRepository;
    CreateOrderService createOrderService;

    public List<StopListItemResponse> getStopList() {
        List<StopListItemResponse> stopList = new ArrayList<>();

        for (Dish dish : dishRepository.findAll(Sort.by("id"))) {
            CreateOrderRequest request = new CreateOrderRequest(
                    List.of(new OrderItemRequest(dish.getId(), 1))
            );

            try {
                createOrderService.checkAvailability(request);
            } catch (OrderUnavailableException exception) {
                stopList.add(new StopListItemResponse(
                        dish.getId(), dish.getName(), exception.getMessage()
                ));
            }
        }

        return stopList;
    }
}