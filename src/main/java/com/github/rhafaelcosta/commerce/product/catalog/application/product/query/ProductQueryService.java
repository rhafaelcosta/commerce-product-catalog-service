package com.github.rhafaelcosta.commerce.product.catalog.application.product.query;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;

import java.util.UUID;

public interface ProductQueryService {

    ProductDetailOutput findById(UUID productId);

    PageModel<ProductSummaryOutput> filter(Integer size, Integer number);

}