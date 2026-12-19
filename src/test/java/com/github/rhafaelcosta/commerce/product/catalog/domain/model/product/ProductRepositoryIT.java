package com.github.rhafaelcosta.commerce.product.catalog.domain.model.product;

import com.github.rhafaelcosta.commerce.product.catalog.TestcontainerMongoDBConfig;
import com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.MongoConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;


@Slf4j
@DataMongoTest
@Import({MongoConfig.class, TestcontainerMongoDBConfig.class})
class ProductRepositoryIT {

    @Autowired
    private ProductRepository productRepository;

    @Test
    public void shouldFilter() {
        Page<ProductNameProjection> products = productRepository
                .findAllByEnabled(true, PageRequest.of(0, 3));
        products.forEach(p -> log.info("Product - Id: {} Name: {}", p.id(), p.name()));
    }

}