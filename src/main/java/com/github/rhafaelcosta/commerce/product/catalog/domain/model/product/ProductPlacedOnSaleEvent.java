package com.github.rhafaelcosta.commerce.product.catalog.domain.model.product;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Builder
@ToString
public class ProductPlacedOnSaleEvent {

    private UUID productId;

    private BigDecimal salePrice;

    private BigDecimal regularPrice;

    @Builder.Default
    private OffsetDateTime placedOnSaleAt = OffsetDateTime.now();
}
