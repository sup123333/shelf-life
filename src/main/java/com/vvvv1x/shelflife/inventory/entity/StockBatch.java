package com.vvvv1x.shelflife.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StockBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    @Setter
    Ingredient ingredient;

    @ManyToOne
    @Setter
    Delivery delivery;

    @Setter
    int receivedQuantity;

    @Setter
    int remainingQuantity;

    @Setter
    Instant expiresAt;

    public StockBatch(Ingredient ingredient, Delivery delivery, int receivedQuantity, Instant expiresAt) {
        this.ingredient = ingredient;
        this.delivery = delivery;
        this.receivedQuantity = receivedQuantity;
        this.expiresAt = expiresAt;
        this.remainingQuantity = receivedQuantity;
    }
}
