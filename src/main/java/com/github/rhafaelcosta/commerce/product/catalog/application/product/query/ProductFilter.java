package com.github.rhafaelcosta.commerce.product.catalog.application.product.query;

import com.github.rhafaelcosta.commerce.product.catalog.application.utility.SortablePageFilter;
import lombok.*;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductFilter extends SortablePageFilter<ProductFilter.SortType> {

    private String term;

    private Boolean enabled;
    private Boolean inStock;
    private Boolean hasDiscount;

    private BigDecimal priceTo;
    private BigDecimal priceFrom;

    private UUID[] categoriesId;

    private OffsetDateTime addedAtTo;
    private OffsetDateTime addedAtFrom;

    @Override
    public SortType getSortByPropertyOrDefault() {
        return SortType.ADDED_AT;
    }

    @Override
    public Sort.Direction getSortDirectionOrDefault() {
        return Sort.Direction.ASC;
    }

    @Getter
    @RequiredArgsConstructor
    public enum SortType {
        ADDED_AT("addedAt"),
        SALE_PRICE("salePrice");

        private final String propertyName;
    }

}