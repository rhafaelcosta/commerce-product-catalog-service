package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.product;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductDetailOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductQueryService;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductSummaryOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.utility.Mapper;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.Product;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.ProductNotFoundException;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductQueryServiceImpl implements ProductQueryService {

    private final Mapper mapper;
    private final ProductRepository productRepository;

    @Override
    public ProductDetailOutput findById(UUID productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
        return mapper.convert(product, ProductDetailOutput.class);
    }

    @Override
    public PageModel<ProductSummaryOutput> filter(Integer size, Integer number) {
        return null;
    }

}