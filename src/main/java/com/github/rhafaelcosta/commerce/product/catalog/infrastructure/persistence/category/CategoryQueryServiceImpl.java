package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.category;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryDetailOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryFilter;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryQueryService;
import com.github.rhafaelcosta.commerce.product.catalog.application.utility.Mapper;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.Category;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.CategoryNotFoundException;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryQueryServiceImpl implements CategoryQueryService {

    private final Mapper mapper;
    private final MongoOperations mongoOperations;
    private final CategoryRepository categoryRepository;

    private static final String NAME = "name";
    private static final String ENABLED = "enabled";

    @Override
    public CategoryDetailOutput findById(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        return mapper.convert(category, CategoryDetailOutput.class);
    }

    @Override
    public PageModel<CategoryDetailOutput> filter(CategoryFilter filter) {
        PageRequest pageable = PageRequest.of(filter.getPage(), filter.getSize(), sortWith(filter));

        Query query = queryWith(filter);
        Query pagedQuery = query.with(pageable);
        long totalElements = mongoOperations.count(query, Category.class);

        List<CategoryDetailOutput> categories = mongoOperations
                .find(pagedQuery, Category.class)
                .stream()
                .map(product -> mapper.convert(product, CategoryDetailOutput.class))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / pageable.getPageSize());

        return PageModel.<CategoryDetailOutput>builder()
                .content(categories)
                .number(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
    }



    private Sort sortWith(CategoryFilter filter) {
        return Sort.by(
                filter.getSortDirectionOrDefault(),
                filter.getSortByPropertyOrDefault().getPropertyName()
        );
    }

    private Query queryWith(CategoryFilter filter) {
        Query query = new Query();

        addEnabledCriteria(query, filter);
        addNameCriteria(query, filter);

        return query;
    }

    private void addEnabledCriteria(Query query, CategoryFilter filter) {
        if (filter.getEnabled() != null) {
            query.addCriteria(
                    Criteria.where(ENABLED).is(filter.getEnabled())
            );
        }
    }

    private void addNameCriteria(Query query, CategoryFilter filter) {
        if (StringUtils.isNotBlank(filter.getName())) {
            query.addCriteria(
                    Criteria.where(NAME).regex(filter.getName(), "i")
            );
        }
    }

}