package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.PurchaseSuggestionResponse;
import com.vvvv1x.shelflife.inventory.entity.Ingredient;
import com.vvvv1x.shelflife.inventory.entity.RecipeItem;
import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import com.vvvv1x.shelflife.inventory.repository.RecipeItemRepository;
import com.vvvv1x.shelflife.inventory.repository.StockBatchRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class PurchaseSuggestionService {
    RecipeItemRepository recipeItemRepository;
    StockBatchRepository stockBatchRepository;

    @Transactional(readOnly = true)
    public List<PurchaseSuggestionResponse> getSuggestions() {
        Map<Long, Ingredient> ingredients = new TreeMap<>();
        Map<Long, Long> targetQuantities = new HashMap<>();
        List<PurchaseSuggestionResponse> suggestions = new ArrayList<>();
        Instant now = Instant.now();

        for (RecipeItem item : recipeItemRepository.findAll()) {
            Ingredient ingredient = item.getIngredient();
            Long ingredientId = ingredient.getId();
            int quantityPerPortion = item.getQuantityPerPortion();

            if (quantityPerPortion <= 0) {
                throw new IllegalStateException("Некорректное количество в техкарте блюда с ID "
                        + item.getDish().getId());
            }

            ingredients.put(ingredientId, ingredient);
            targetQuantities.merge(ingredientId, (long) quantityPerPortion, Math::addExact);
        }

        for (Ingredient ingredient : ingredients.values()) {
            Long ingredientId = ingredient.getId();
            long targetQuantity = targetQuantities.get(ingredientId);
            long availableQuantity = 0;

            for (StockBatch batch : stockBatchRepository.findUsableBatches(ingredientId, now)) {
                availableQuantity += batch.getRemainingQuantity();
            }

            long suggestedQuantity = targetQuantity - availableQuantity;

            if (suggestedQuantity > 0) {
                suggestions.add(new PurchaseSuggestionResponse(
                        ingredientId,
                        ingredient.getName(),
                        ingredient.getUnit(),
                        targetQuantity,
                        availableQuantity,
                        suggestedQuantity
                ));
            }
        }

        return suggestions;
    }
}