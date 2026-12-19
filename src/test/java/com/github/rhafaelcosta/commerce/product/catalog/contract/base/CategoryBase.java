package com.github.rhafaelcosta.commerce.product.catalog.contract.base;

import com.github.rhafaelcosta.commerce.product.catalog.application.PageModel;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.management.CategoryInput;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.management.CategoryManagementService;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryDetailOutput;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryFilter;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryOutputTestDataBuilder;
import com.github.rhafaelcosta.commerce.product.catalog.application.category.query.CategoryQueryService;
import com.github.rhafaelcosta.commerce.product.catalog.presentation.CategoryController;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;

@WebMvcTest(controllers = CategoryController.class)
public class CategoryBase {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private CategoryQueryService categoryQueryService;

    @MockitoBean
    private CategoryManagementService categoryManagementService;

    public static final UUID validCategoryId = UUID.fromString("f5ab7a1e-37da-41e1-892b-a1d38275c2f2");

    public static final UUID createdCategoryId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.webAppContextSetup(context)
                .defaultResponseCharacterEncoding(StandardCharsets.UTF_8).build());

        RestAssuredMockMvc.enableLoggingOfRequestAndResponseIfValidationFails();

        when(categoryQueryService.filter(Mockito.any()))
                .then(answer -> {
                    CategoryFilter filter = answer.getArgument(0);
                    return PageModel.<CategoryDetailOutput>builder()
                            .number(0)
                            .size(filter.getSize())
                            .totalPages(1)
                            .totalElements(2)
                            .content(
                                    List.of(
                                            CategoryOutputTestDataBuilder.aCategory().build(),
                                            CategoryOutputTestDataBuilder.aDisabledCategory().build()
                                    )
                            ).build();
                });

        when(categoryQueryService.findById(validCategoryId))
                .thenReturn(CategoryOutputTestDataBuilder.aCategory().id(validCategoryId).build());

        when(categoryManagementService.create(Mockito.any(CategoryInput.class)))
                .thenReturn(createdCategoryId);

        when(categoryQueryService.findById(createdCategoryId))
                .thenReturn(CategoryOutputTestDataBuilder.aCategory().id(createdCategoryId).build());
    }

}