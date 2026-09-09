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
import org.bson.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.stereotype.Service;

import java.util.*;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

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

        PageRequest pageRequest = PageRequest.of(
                filter.getPage(),
                filter.getSize()
        );

        Optional<TextCriteria> textCriteria = buildTextCriteria(filter);
        Optional<Criteria> criteria = buildCriteria(filter);

        long totalElements = count(criteria, textCriteria);
        if (totalElements == 0L) {
            return PageModel.<ProductSummaryOutput>builder()
                    .number(0)
                    .size(0)
                    .totalPages(0)
                    .totalElements(0)
                    .build();
        }

        List<AggregationOperation> operations = new ArrayList<>();
        textCriteria.ifPresent(c -> {
            operations.add(match(c));
            AggregationOperation addTextScoreField = context ->
                    new Document("$addFields", new Document("score", new Document("$meta", "textScore")));
            operations.add(addTextScoreField);
        });
        criteria.ifPresent(c -> operations.add(match(c)));
        
        operations.addAll(Arrays.asList(
                lookup("categories", "categoryId", "_id", "category"),
                unwind("$category"),
                sort(sortWith(filter)),
                projectionForSummary(),
                skip(pageRequest.getOffset()),
                limit(filter.getSize())
        ));

        Aggregation aggregation = newAggregation(operations);

        List<ProductSummaryOutput> productSummaryOutputs = mongoOperations
                .aggregate(aggregation, Product.class, ProductSummaryOutput.class)
                .getMappedResults();

        int totalPages = (int) Math.ceil((double) totalElements / (double) filter.getSize());

        return PageModel.<ProductSummaryOutput>builder()
                .content(productSummaryOutputs)
                .number(filter.getPage())
                .size(filter.getSize())
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();

    }

    private Long count(Optional<Criteria> criteria, Optional<TextCriteria> textCriteria) {
        Query query = new Query();
        textCriteria.ifPresent(query::addCriteria);
        criteria.ifPresent(query::addCriteria);

        return mongoOperations.count(query, Product.class);
    }

    private Sort sortWith(ProductFilter filter) {
        if (StringUtils.isNotBlank(filter.getTerm())) {
            return Sort.by("score");
        }

        return Sort.by(
                filter.getSortDirectionOrDefault(),
                filter.getSortByPropertyOrDefault().getPropertyName()
        );
    }

    private ProjectionOperation projectionForSummary() {
        return project()
                .and("_id").as("_id")
                .and("addedAt").as("addedAt")
                .and("name").as("name")
                .and("brand").as("brand")
                .and("regularPrice").as("regularPrice")
                .and("salePrice").as("salePrice")
                .and("enabled").as("enabled")
                .and("quantityInStock").as("quantityInStock")
                .and("discountPercentageRounded").as("discountPercentageRounded")
                .and("score").as("score")
                .and("category._id").as("category._id")
                .and("category.name").as("category.name")
                .and("score").as("score")
                .andExpression("quantityInStock > 0").as("inStock")
                .andExpression("salePrice < regularPrice").as("hasDiscount")
                .and(StringOperators.Substr.valueOf("description")
                        .substring(0, 50)).as("shortDescription")
                ;
    }

    public Optional<TextCriteria> buildTextCriteria(ProductFilter filter) {
        if (StringUtils.isNotBlank(filter.getTerm())) {
            return Optional.of(TextCriteria.forDefaultLanguage().matching(filter.getTerm()));
        }
        return Optional.empty();
    }

    private Optional<Criteria> buildCriteria(ProductFilter filter) {
        List<CriteriaDefinition> criteria = new ArrayList<>();

        addPriceCriteria(filter).ifPresent(criteria::add);
        addStockCriteria(filter).ifPresent(criteria::add);
        addEnabledCriteria(filter).ifPresent(criteria::add);
        addAddedAtCriteria(filter).ifPresent(criteria::add);
        addDiscountCriteria(filter).ifPresent(criteria::add);
        addCategoryCriteria(filter).ifPresent(criteria::add);

        if (criteria.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new Criteria().andOperator(criteria.toArray(new Criteria[0])));
    }

    private Optional<CriteriaDefinition> addEnabledCriteria(ProductFilter filter) {
        if (filter.getEnabled() == null) {
            return Optional.empty();
        }

        return Optional.of(
                Criteria.where(ProductMongoFields.ENABLED).is(filter.getEnabled())
        );
    }

    private Optional<CriteriaDefinition> addAddedAtCriteria(ProductFilter filter) {
        if (filter.getAddedAtFrom() == null && filter.getAddedAtTo() == null) {
            return Optional.empty();
        }

        Criteria criteria = Criteria.where(ProductMongoFields.ADDED_AT);

        if (filter.getAddedAtFrom() != null) {
            criteria.gte(filter.getAddedAtFrom());
        }

        if (filter.getAddedAtTo() != null) {
            criteria.lte(filter.getAddedAtTo());
        }

        return Optional.of(criteria);
    }

    private Optional<CriteriaDefinition> addPriceCriteria(ProductFilter filter) {
        if (filter.getPriceFrom() == null && filter.getPriceTo() == null) {
            return Optional.empty();
        }

        Criteria criteria = Criteria.where(ProductMongoFields.SALE_PRICE);

        if (filter.getPriceFrom() != null) {
            criteria.gte(filter.getPriceFrom());
        }

        if (filter.getPriceTo() != null) {
            criteria.lte(filter.getPriceTo());
        }

        return Optional.of(criteria);
    }

    private Optional<Criteria> addDiscountCriteria(ProductFilter filter) {
        if (filter.getHasDiscount() == null) {
            return Optional.empty();
        }

        if (Boolean.TRUE.equals(filter.getHasDiscount())) {
            return Optional.of(
                    Criteria.expr(
                            ComparisonOperators.valueOf(ProductMongoFields.SALE_PRICE)
                                    .lessThan(ProductMongoFields.REGULAR_PRICE)
                    )
            );
        }

        return Optional.of(
                Criteria.expr(
                        ComparisonOperators.valueOf(ProductMongoFields.SALE_PRICE)
                                .greaterThanEqualTo(ProductMongoFields.REGULAR_PRICE)
                )
        );
    }

    private Optional<CriteriaDefinition> addStockCriteria(ProductFilter filter) {
        if (filter.getInStock() == null) {
            return Optional.empty();
        }

        Criteria criteria = Boolean.TRUE.equals(filter.getInStock())
                ? Criteria.where(ProductMongoFields.QUANTITY_IN_STOCK).gt(0)
                : Criteria.where(ProductMongoFields.QUANTITY_IN_STOCK).is(0);

        return Optional.of(criteria);
    }

    private Optional<CriteriaDefinition> addCategoryCriteria(ProductFilter filter) {
        if (filter.getCategoriesId() == null || filter.getCategoriesId().length == 0) {
            return Optional.empty();
        }

        return Optional.of(
                Criteria.where(ProductMongoFields.CATEGORY_ID).in((Object[]) filter.getCategoriesId())
        );
    }

}