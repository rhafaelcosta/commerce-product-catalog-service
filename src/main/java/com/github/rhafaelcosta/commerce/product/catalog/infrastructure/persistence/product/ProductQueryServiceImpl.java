package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.product;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductDetailOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductFilter;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductQueryService;
import com.github.rhafaelcosta.commerce.product.catalog.application.product.query.ProductSummaryOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.utility.Mapper;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.Product;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.ProductNotFoundException;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.AggregationExpressionCriteria;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductQueryServiceImpl implements ProductQueryService {

    private final Mapper mapper;
    private final MongoOperations mongoOperations;
    private final ProductRepository productRepository;

    @Override
    public ProductDetailOutput findById(UUID productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
        return mapper.convert(product, ProductDetailOutput.class);
    }

    @Override
    public PageModel<ProductSummaryOutput> filter(ProductFilter filter) {
        PageRequest pageable = PageRequest.of(
                filter.getPage(),
                filter.getSize(),
                sortWith(filter)
        );

        Query query = queryWith(filter);

        long totalElements = mongoOperations.count(query, Product.class);

        Query pagedQuery = query.with(pageable);

        List<ProductSummaryOutput> products = mongoOperations
                .find(pagedQuery, Product.class)
                .stream()
                .map(product -> mapper.convert(product, ProductSummaryOutput.class))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / pageable.getPageSize());

        return PageModel.<ProductSummaryOutput>builder()
                .content(products)
                .number(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
    }

    private Sort sortWith(ProductFilter filter) {
        return Sort.by(
                filter.getSortDirectionOrDefault(),
                filter.getSortByPropertyOrDefault().getPropertyName()
        );
    }

    private Query queryWith(ProductFilter filter) {
        Query query = new Query();

        addEnabledCriteria(query, filter);
        addAddedAtCriteria(query, filter);
        addPriceCriteria(query, filter);
        addDiscountCriteria(query, filter);
        addStockCriteria(query, filter);
        addCategoryCriteria(query, filter);
        addTermCriteria(query, filter);

        return query;
    }

    private void addEnabledCriteria(Query query, ProductFilter filter) {
        if (filter.getEnabled() != null) {
            query.addCriteria(
                    Criteria.where(ProductMongoFields.ENABLED).is(filter.getEnabled())
            );
        }
    }

    private void addAddedAtCriteria(Query query, ProductFilter filter) {
        if (filter.getAddedAtFrom() != null) {
            query.addCriteria(
                    Criteria.where(ProductMongoFields.ADDED_AT).gte(filter.getAddedAtFrom())
            );
        }

        if (filter.getAddedAtTo() != null) {
            query.addCriteria(
                    Criteria.where(ProductMongoFields.ADDED_AT).lte(filter.getAddedAtTo())
            );
        }
    }

    private void addPriceCriteria(Query query, ProductFilter filter) {
        if (filter.getPriceFrom() == null && filter.getPriceTo() == null) {
            return;
        }

        Criteria criteria = Criteria.where(ProductMongoFields.SALE_PRICE);

        if (filter.getPriceFrom() != null) {
            criteria.gte(filter.getPriceFrom());
        }

        if (filter.getPriceTo() != null) {
            criteria.lte(filter.getPriceTo());
        }

        query.addCriteria(criteria);
    }

    private void addDiscountCriteria(Query query, ProductFilter filter) {
        if (filter.getHasDiscount() == null) {
            return;
        }

        query.addCriteria(
                AggregationExpressionCriteria.whereExpr(
                        filter.getHasDiscount()
                                ? ComparisonOperators.valueOf(ProductMongoFields.SALE_PRICE)
                                .lessThan(ProductMongoFields.REGULAR_PRICE)
                                : ComparisonOperators.valueOf(ProductMongoFields.SALE_PRICE)
                                .equalTo(ProductMongoFields.REGULAR_PRICE)
                )
        );
    }

    private void addStockCriteria(Query query, ProductFilter filter) {
        if (filter.getInStock() == null) {
            return;
        }

        query.addCriteria(
                filter.getInStock()
                        ? Criteria.where(ProductMongoFields.QUANTITY_IN_STOCK).gt(0)
                        : Criteria.where(ProductMongoFields.QUANTITY_IN_STOCK).is(0)
        );
    }

    private void addCategoryCriteria(Query query, ProductFilter filter) {
        if (filter.getCategoriesId() != null && filter.getCategoriesId().length > 0) {
            query.addCriteria(
                    Criteria.where(ProductMongoFields.CATEGORY_ID)
                            .in((Object[]) filter.getCategoriesId())
            );
        }
    }

    private void addTermCriteria(Query query, ProductFilter filter) {
        if (StringUtils.isBlank(filter.getTerm())) {
            return;
        }

        String regexExpression = String.format(ProductMongoFields.FIND_WORD_REGEX, filter.getTerm());
        query.addCriteria(
                new Criteria().orOperator(
                        Criteria.where(ProductMongoFields.NAME).regex(regexExpression),
                        Criteria.where(ProductMongoFields.BRAND).regex(regexExpression),
                        Criteria.where(ProductMongoFields.DESCRIPTION).regex(regexExpression)
                )
        );
    }

}