package com.vvvv1x.shelflife.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    RestaurantOrder order;

    @ManyToOne
    @JoinColumn(name = "dish_id", nullable = false)
    Dish dish;

    int portions;

    public OrderItem(RestaurantOrder order, Dish dish, int portions) {
        this.order = order;
        this.dish = dish;
        this.portions = portions;
    }
}
