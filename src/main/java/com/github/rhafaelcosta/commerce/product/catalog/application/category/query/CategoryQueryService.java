package com.github.rhafaelcosta.commerce.product.catalog.application.category.query;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;

import java.util.UUID;

public interface CategoryQueryService {

    PageModel<CategoryDetailOutput> filter(Integer size, Integer number);

    CategoryDetailOutput findById(UUID categoryId);

}