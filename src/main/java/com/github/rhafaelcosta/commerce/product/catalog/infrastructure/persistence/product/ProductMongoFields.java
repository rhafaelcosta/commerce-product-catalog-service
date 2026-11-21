package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.product;

public class ProductMongoFields {

    private ProductMongoFields() {
    }

    public static final String ENABLED = "enabled";
    public static final String ADDED_AT = "addedAt";
    public static final String SALE_PRICE = "salePrice";
    public static final String CATEGORY_ID = "category.id";
    public static final String REGULAR_PRICE = "regularPrice";
    public static final String QUANTITY_IN_STOCK = "quantityInStock";

}
