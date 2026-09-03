package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.persistence.category;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;
import com.github.rhafaelcosta.commerce.product.catalog.application.ResourceNotFoundException;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryDetailOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryQueryService;
import com.github.rhafaelcosta.commerce.product.catalog.application.utility.Mapper;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.Category;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.CategoryNotFoundException;
import com.github.rhafaelcosta.commerce.product.catalog.domain.model.category.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryQueryServiceImpl implements CategoryQueryService {

    private final Mapper mapper;
    private final CategoryRepository categoryRepository;

    @Override
    public PageModel<CategoryDetailOutput> filter(Integer size, Integer number) {
        return null;
    }

    @Override
    public CategoryDetailOutput findById(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        return mapper.convert(category, CategoryDetailOutput.class);
    }

}