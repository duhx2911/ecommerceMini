package com.shopapi.ecommerceMini.dto.request.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequest(
        @NotNull(message = "Phải chọn sản phẩm")
        @Positive
        Long productId,

        @NotNull(message = "Phải nhập số lượng")
        @Min(value = 1, message = "Số lượng tối thiểu {value}")
        @Max(value = 99, message = "Số lượng tối đa {value}")
        Integer quantity
) {
}
