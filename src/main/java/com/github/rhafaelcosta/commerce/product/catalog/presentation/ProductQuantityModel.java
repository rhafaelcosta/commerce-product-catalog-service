package com.github.rhafaelcosta.commerce.product.catalog.presentation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductQuantityModel {

    @Min(1)
    @NotNull
    private Integer quantity;

}