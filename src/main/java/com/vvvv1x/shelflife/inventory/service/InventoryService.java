package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.CreateDeliveryRequest;
import com.vvvv1x.shelflife.inventory.dto.DeliveryItemRequest;
import com.vvvv1x.shelflife.inventory.entity.Delivery;
import com.vvvv1x.shelflife.inventory.entity.Ingredient;
import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import com.vvvv1x.shelflife.inventory.repository.DeliveryRepository;
import com.vvvv1x.shelflife.inventory.repository.IngredientRepository;
import com.vvvv1x.shelflife.inventory.repository.StockBatchRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InventoryService {
    DeliveryRepository deliveryRepository;
    IngredientRepository ingredientRepository;
    StockBatchRepository stockBatchRepository;
    ZoneId restaurantZone = ZoneId.of("Europe/Moscow");

    @Transactional
    public void getDelivery(CreateDeliveryRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Список позиций не может быть пуст");
        }
        if(request.deliveryNum() == null || request.deliveryNum().isBlank()){
            throw  new IllegalArgumentException("Номер поставки не заполнен");
        }
        if(request.receivedOn() == null){
            throw new IllegalArgumentException("Дата получения не указана");
        }

        for (DeliveryItemRequest item : request.items()) {
            if (item == null ) {
                throw new IllegalArgumentException("Позиция поставки не указана");
            }
            if (item.quantity() == null || item.quantity() <= 0){
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }
            if (item.shelfLifeDays() == null || item.shelfLifeDays() <= 0) {
                throw new IllegalArgumentException(("Срок хранения должен быть больше нуля"));
            }
            if (item.ingredientId() == null || item.ingredientId() <= 0) {
                throw new IllegalArgumentException("Некорректный ввод ID");
            }
        }
        Delivery delivery = new Delivery();
        delivery.setDeliveryNum(request.deliveryNum());
        delivery.setReceivedOn(request.receivedOn());
        delivery.setCreatedAt(Instant.now());

        Delivery savedDelivery = deliveryRepository.save(delivery);

        for (DeliveryItemRequest item : request.items()) {
            LocalDate expiryDate = request.receivedOn().plusDays(item.shelfLifeDays());
            Instant expiresAt = expiryDate.atStartOfDay(restaurantZone).toInstant();
           Ingredient ingredient = ingredientRepository.findById(item.ingredientId()).orElseThrow(() ->
                    new IllegalArgumentException("Ингридиента с id: " + item.ingredientId() + " нет"));

            StockBatch batch = new StockBatch(ingredient, savedDelivery, item.quantity(), expiresAt);
            stockBatchRepository.save(batch);
        }
    }
}
