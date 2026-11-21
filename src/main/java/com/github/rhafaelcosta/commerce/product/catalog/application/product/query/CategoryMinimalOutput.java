package com.github.rhafaelcosta.commerce.product.catalog.application.product.query;

import com.github.rhafaelcosta.commerce.product.catalog.infrastructure.utility.Slugfier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryMinimalOutput {
    private UUID id;
    private String name;
    private Boolean enabled;

    public String getSlug() {
        return Slugfier.slugify(this.getName());
    }

}