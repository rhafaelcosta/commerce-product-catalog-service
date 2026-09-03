package com.github.rhafaelcosta.commerce.product.catalog.domain.model.product;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface ProductRepository extends MongoRepository<Product, UUID> {
}