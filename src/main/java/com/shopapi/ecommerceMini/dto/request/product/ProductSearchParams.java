package com.shopapi.ecommerceMini.dto.request.product;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductSearchParams(
        @Size(max = 100, message = "Từ khóa tối đa {max} ký tự")
        String keyword,

        @Positive(message = "categoryId không hợp lệ")
        Long categoryId,

        @PositiveOrZero(message = "minPrice không được âm")
        BigDecimal minPrice,

        @PositiveOrZero(message = "maxPrice không được âm")
        BigDecimal maxPrice
) {
    @AssertTrue(message = "minPrice phải nhỏ hơn hoặc bằng maxPrice")
    public boolean isPriceRangeValid() {
        return minPrice == null || maxPrice == null || minPrice.compareTo(maxPrice) <= 0;
    }
}
