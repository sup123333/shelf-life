package com.vvvv1x.shelflife.inventory.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RecipeItem {
    @Id
    Long id;

    @Setter
    @ManyToOne
    Dish dish;

    @Setter
    @ManyToOne
    Ingredient ingredient;

    @Setter
    Integer quantityPerPortion;
}
