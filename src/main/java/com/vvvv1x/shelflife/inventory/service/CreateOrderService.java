package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.CreateOrderRequest;
import com.vvvv1x.shelflife.inventory.dto.OrderItemRequest;
import com.vvvv1x.shelflife.inventory.entity.*;
import com.vvvv1x.shelflife.inventory.repository.*;
import org.springframework.transaction.annotation.Transactional;
import com.vvvv1x.shelflife.inventory.exception.OrderUnavailableException;
import java.time.Instant;
import java.util.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CreateOrderService {
    RecipeItemRepository recipeItemRepository;
    StockBatchRepository stockBatchRepository;
    RestaurantOrderRepository restaurantOrderRepository;
    OrderItemRepository orderItemRepository;
    DishRepository dishRepository;
    StockDeductionRepository stockDeductionRepository;

    @Transactional(readOnly = true)
    public Map<Long, Long> calculateRequiredIngredients(CreateOrderRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Список позиций заказа не может быть пустым");
        }

        Map<Long, Long> requiredIngredients = new HashMap<>();

        for (OrderItemRequest item : request.items()) {
            if (item == null) {
                throw new IllegalArgumentException("Позиция заказа не указана");
            }
            if (item.dishId() == null || item.dishId() <= 0) {
                throw new IllegalArgumentException("ID блюда должен быть больше нуля");
            }
            if (item.portions() == null || item.portions() <= 0) {
                throw new IllegalArgumentException("Количество порций должно быть больше нуля");
            }

            List<RecipeItem> recipe = recipeItemRepository.findAllByDish_Id(item.dishId());

            if (recipe.isEmpty()) {
                throw new OrderUnavailableException("Техкарта блюда с ID " + item.dishId() + " не найдена");
            }

            for (RecipeItem recipeItem : recipe) {
                Long ingredientId = recipeItem.getIngredient().getId();
                int quantityPerPortion = recipeItem.getQuantityPerPortion();
                if (quantityPerPortion <= 0) {
                    throw new IllegalStateException("Некорректное количество в техкарте блюда с ID " + item.dishId());
                }
                long requiredQuantity = (long) quantityPerPortion * item.portions();

                requiredIngredients.merge(ingredientId, requiredQuantity, Math::addExact);
            }
        }

        return requiredIngredients;
    }

    @Transactional(readOnly = true)
    public void checkAvailability(CreateOrderRequest request) {
        Map<Long, Long> requiredIngredients = calculateRequiredIngredients(request);
        Instant now = Instant.now();

        for (Map.Entry<Long, Long> entry : requiredIngredients.entrySet()) {
            Long ingredientId = entry.getKey();
            long requiredQuantity = entry.getValue();
            List<StockBatch> batches = stockBatchRepository.findUsableBatches(ingredientId, now);
            long availableQuantity = 0;

            for (StockBatch batch : batches) {
                availableQuantity += batch.getRemainingQuantity();
            }

            if (availableQuantity < requiredQuantity) {
                throw new OrderUnavailableException("Недостаточно ингредиента с ID " + ingredientId
                        + ". Нужно " + requiredQuantity + ", доступно " + availableQuantity);
            }
        }
    }

    private Map<StockBatch, Integer> deductIngredients(CreateOrderRequest request) {
        Map<Long, Long> requiredIngredients = new TreeMap<>(calculateRequiredIngredients(request));
        Map<StockBatch, Integer> deductedQuantities = new LinkedHashMap<>();
        Instant now = Instant.now();

        for (Map.Entry<Long, Long> entry : requiredIngredients.entrySet()) {
            Long ingredientId = entry.getKey();
            long remainingToDeduct = entry.getValue();
            List<StockBatch> batches = stockBatchRepository.findUsableBatchesForUpdate(ingredientId, now);

            for (StockBatch batch : batches) {
                int quantityFromBatch = (int) Math.min(remainingToDeduct, batch.getRemainingQuantity());
                batch.setRemainingQuantity(batch.getRemainingQuantity() - quantityFromBatch);
                remainingToDeduct -= quantityFromBatch;
                deductedQuantities.put(batch, quantityFromBatch);

                if (remainingToDeduct == 0) {
                    break;
                }
            }

            if (remainingToDeduct > 0) {
                throw new OrderUnavailableException("Недостаточно ингредиента с ID " + ingredientId
                        + ". Не хватает " + remainingToDeduct);
            }
        }

        return deductedQuantities;
    }

    @Transactional
    public Long createOrder(CreateOrderRequest request) {
        Map<StockBatch, Integer> deductedQuantities = deductIngredients(request);
        RestaurantOrder savedOrder = restaurantOrderRepository.save(new RestaurantOrder(Instant.now()));

        for (OrderItemRequest item : request.items()) {
            Dish dish = dishRepository.getReferenceById(item.dishId());
            orderItemRepository.save(new OrderItem(savedOrder, dish, item.portions()));
        }

        for (Map.Entry<StockBatch, Integer> deduction : deductedQuantities.entrySet()) {
            stockDeductionRepository.save(new StockDeduction(
                    savedOrder, deduction.getKey(), deduction.getValue()
            ));
        }

        return savedOrder.getId();
    }
}
