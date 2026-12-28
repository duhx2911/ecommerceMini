package com.shopapi.ecommerceMini.dto.response.product;

import com.shopapi.ecommerceMini.domain.ProductStatus;
import com.shopapi.ecommerceMini.dto.response.category.CategoryResponse;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductDetailResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        ProductStatus status,
        CategoryResponse category,
        Instant createdAt,
        Instant updatedAt
) {
}
