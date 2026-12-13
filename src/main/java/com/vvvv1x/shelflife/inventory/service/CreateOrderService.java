package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.CreateOrderRequest;
import com.vvvv1x.shelflife.inventory.dto.OrderItemRequest;
import com.vvvv1x.shelflife.inventory.entity.RecipeItem;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.vvvv1x.shelflife.inventory.repository.RecipeItemRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CreateOrderService {
    RecipeItemRepository recipeItemRepository;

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
                throw new IllegalArgumentException("Техкарта блюда с ID " + item.dishId() + " не найдена");
            }

            for (RecipeItem recipeItem : recipe) {
                Long ingredientId = recipeItem.getIngredient().getId();
                long requiredQuantity = (long) recipeItem.getQuantityPerPortion() * item.portions();

                requiredIngredients.merge(ingredientId, requiredQuantity, Math::addExact);
            }
        }

        return requiredIngredients;
    }
}
