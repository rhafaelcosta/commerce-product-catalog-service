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
public class ProductPriceChangedEvent {

    private UUID productId;

    private BigDecimal oldSalePrice;

    private BigDecimal oldRegularPrice;

    private BigDecimal newSalePrice;

    private BigDecimal newRegularPrice;

    @Builder.Default
    private OffsetDateTime changedAt = OffsetDateTime.now();
}