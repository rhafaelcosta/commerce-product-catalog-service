package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.listener.category;

import com.github.rhafaelcosta.commerce.product.catalog.application.category.event.CategoryUpdatedEvent;
import com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.category.ProductCategoryUpdater;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class CategoryEventListener {

    private final ProductCategoryUpdater productCategoryUpdater;

    @Async
    @EventListener
    public void handle(CategoryUpdatedEvent categoryUpdatedEvent) {
        productCategoryUpdater.copyCategoryDataToProducts(categoryUpdatedEvent);
        log.info("Category updated received: {}", categoryUpdatedEvent.getCategoryId());
    }

}