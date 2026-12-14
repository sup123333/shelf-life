package com.vvvv1x.shelflife.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StockDeduction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    RestaurantOrder order;

    @ManyToOne
    @JoinColumn(name = "stock_batch_id", nullable = false)
    StockBatch stockBatch;

    int quantity;

    public StockDeduction(RestaurantOrder order, StockBatch stockBatch, int quantity) {
        this.order = order;
        this.stockBatch = stockBatch;
        this.quantity = quantity;
    }
}